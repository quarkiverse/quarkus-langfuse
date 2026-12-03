package io.quarkiverse.aitelemetry.migration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.SourceFile;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.gradle.trait.GradleDependency;
import org.openrewrite.groovy.tree.G;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Expression;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaSourceFile;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.kotlin.tree.K;
import org.openrewrite.marker.Markers;
import org.openrewrite.properties.PropertiesIsoVisitor;
import org.openrewrite.properties.tree.Properties;

/**
 * Removes the declared version of the matching Gradle dependencies, and every version variable or property that only those
 * versions used, in one run.
 * <p>
 * Only dependencies declared in a top-level {@code dependencies {}} block lose their version, because that is where
 * {@code AddPlatformDependency} adds the BOM. Removed declarations: {@code def x = …}, Kotlin {@code val x = …} and
 * {@code val x: String by project}, {@code x = …} and {@code ext.x = …} assignments, and {@code x=…} in any
 * {@code gradle.properties}. The scan runs on the files as they were before any edit of the run, so it counts the
 * references the run is about to drop separately from all others; a name with any other reference is kept.
 */
public class RemoveGradleDependencyVersions extends ScanningRecipe<RemoveGradleDependencyVersions.References> {

    @Option(displayName = "Group ID", description = "Group ID of the dependencies whose versions are removed.", example = "io.quarkiverse.langfuse")
    private final String groupId;

    @Option(displayName = "Artifact ID pattern", description = "Glob for the artifact IDs.", example = "quarkus-langfuse*")
    private final String artifactIdPattern;

    /**
     * Creates the recipe.
     *
     * @param groupId group ID of the dependencies whose versions are removed
     * @param artifactIdPattern glob for the artifact IDs
     */
    public RemoveGradleDependencyVersions(String groupId, String artifactIdPattern) {
        this.groupId = groupId;
        this.artifactIdPattern = artifactIdPattern;
    }

    /**
     * Returns the group ID of the dependencies whose versions are removed.
     *
     * @return the group ID
     */
    public String getGroupId() {
        return groupId;
    }

    /**
     * Returns the glob for the artifact IDs.
     *
     * @return the artifact ID pattern
     */
    public String getArtifactIdPattern() {
        return artifactIdPattern;
    }

    @Override
    public String getDisplayName() {
        return "Remove Gradle dependency versions and the variables only they used";
    }

    @Override
    public String getDescription() {
        return "Removes the version of matching dependencies in top-level dependencies blocks, and the version variables and gradle.properties entries only those versions referenced.";
    }

    static final class References {
        final Map<String, Integer> all = new HashMap<>();
        final Map<String, Integer> fromMatchingVersions = new HashMap<>();

        boolean isOnlyUsedByMatchingVersions(String name) {
            return fromMatchingVersions.containsKey(name) && fromMatchingVersions.get(name).equals(all.get(name));
        }
    }

    @Override
    public References getInitialValue(ExecutionContext ctx) {
        return new References();
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(References references) {
        return new TreeVisitor<>() {
            @Override
            public Tree visit(Tree tree, ExecutionContext ctx) {
                if ((tree instanceof JavaSourceFile sourceFile) && isGradleScript(sourceFile)) {
                    new ReferenceScanner(references).visit(sourceFile, ctx);
                }
                return tree;
            }
        };
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor(References references) {
        return new TreeVisitor<>() {
            @Override
            public Tree visit(Tree tree, ExecutionContext ctx) {
                if ((tree instanceof JavaSourceFile sourceFile) && isGradleScript(sourceFile)) {
                    return new ScriptEditor(references).visit(sourceFile, ctx);
                } else if ((tree instanceof Properties.File file) && file.getSourcePath().endsWith("gradle.properties")) {
                    return new PropertiesEditor(references).visit(file, ctx);
                }
                return tree;
            }
        };
    }

    private GradleDependency.Matcher matcher() {
        return new GradleDependency.Matcher()
                .groupId(groupId)
                .artifactId(artifactIdPattern);
    }

    private static boolean isGradleScript(SourceFile sourceFile) {
        var name = sourceFile.getSourcePath().getFileName().toString();
        return name.endsWith(".gradle") || name.endsWith(".gradle.kts");
    }

    // The enclosing dependencies {} block is not itself inside another call (subprojects {}, allprojects {}, buildscript {}, ...).
    private static boolean isInTopLevelDependenciesBlock(Cursor dependency) {
        var block = dependency.getParentOrThrow().firstEnclosing(J.MethodInvocation.class);
        return (block != null)
                && "dependencies".equals(block.getSimpleName())
                && (dependency.getParentOrThrow().dropParentUntil(J.MethodInvocation.class::isInstance).getParentOrThrow()
                        .firstEnclosing(J.MethodInvocation.class) == null);
    }

    // rootProject.langfuseVersion, project.ext.langfuseVersion and langfuseVersion all name the same extra property.
    private static String simpleName(String variable) {
        return variable.substring(variable.lastIndexOf('.') + 1);
    }

    private static boolean isDeclarationName(Cursor cursor, J.Identifier identifier) {
        var parent = cursor.getParentTreeCursor().getValue();
        if (parent instanceof J.VariableDeclarations.NamedVariable variable) {
            return variable.getName() == identifier;
        }
        if (parent instanceof J.Assignment assignment) {
            return assignment.getVariable() == identifier;
        }
        return (parent instanceof J.FieldAccess fieldAccess) && (fieldAccess.getName() == identifier)
                && (cursor.getParentTreeCursor().getParentTreeCursor().getValue() instanceof J.Assignment assignment)
                && (assignment.getVariable() == fieldAccess);
    }

    private final class ReferenceScanner extends JavaIsoVisitor<ExecutionContext> {
        private final References references;

        private ReferenceScanner(References references) {
            this.references = references;
        }

        @Override
        public J.Identifier visitIdentifier(J.Identifier identifier, ExecutionContext ctx) {
            if (!isDeclarationName(getCursor(), identifier)) {
                references.all.merge(identifier.getSimpleName(), 1, Integer::sum);
            }
            return super.visitIdentifier(identifier, ctx);
        }

        // findProperty("x"), property('x'), providers.gradleProperty("x"), extra["x"], ...
        @Override
        public J.Literal visitLiteral(J.Literal literal, ExecutionContext ctx) {
            if (literal.getValue() instanceof String value) {
                references.all.merge(value, 1, Integer::sum);
            }
            return super.visitLiteral(literal, ctx);
        }

        @Override
        public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
            matcher().get(getCursor())
                    .filter(dependency -> isInTopLevelDependenciesBlock(getCursor()))
                    .map(GradleDependency::getVersionVariable)
                    .map(RemoveGradleDependencyVersions::simpleName)
                    .ifPresent(name -> references.fromMatchingVersions.merge(name, 1, Integer::sum));
            return super.visitMethodInvocation(method, ctx);
        }
    }

    private final class ScriptEditor extends JavaIsoVisitor<ExecutionContext> {
        private final References references;

        private ScriptEditor(References references) {
            this.references = references;
        }

        @Override
        public J.MethodInvocation visitMethodInvocation(J.MethodInvocation method, ExecutionContext ctx) {
            var m = super.visitMethodInvocation(method, ctx);
            return matcher().get(new Cursor(getCursor().getParentOrThrow(), m))
                    .filter(dependency -> isInTopLevelDependenciesBlock(getCursor()))
                    .map(RemoveGradleDependencyVersions::withoutVersion)
                    .orElse(m);
        }

        @Override
        public J.VariableDeclarations visitVariableDeclarations(J.VariableDeclarations declarations, ExecutionContext ctx) {
            var isRemovable = (declarations.getVariables().size() == 1)
                    && references.isOnlyUsedByMatchingVersions(declarations.getVariables().get(0).getSimpleName());
            return isRemovable ? null : super.visitVariableDeclarations(declarations, ctx);
        }

        @Override
        public J.Assignment visitAssignment(J.Assignment assignment, ExecutionContext ctx) {
            var isStatement = (getCursor().getParentTreeCursor().getValue() instanceof J.Block)
                    || (getCursor().getParentTreeCursor().getValue() instanceof JavaSourceFile);
            var variable = assignment.getVariable();
            var name = (variable instanceof J.Identifier identifier) ? Optional.of(identifier.getSimpleName())
                    : (variable instanceof J.FieldAccess fieldAccess) ? Optional.of(fieldAccess.getSimpleName())
                            : Optional.<String> empty();
            var isRemovable = isStatement && name.filter(references::isOnlyUsedByMatchingVersions).isPresent();
            return isRemovable ? null : super.visitAssignment(assignment, ctx);
        }
    }

    private static final class PropertiesEditor extends PropertiesIsoVisitor<ExecutionContext> {
        private final References references;

        private PropertiesEditor(References references) {
            this.references = references;
        }

        @Override
        public Properties.File visitFile(Properties.File file, ExecutionContext ctx) {
            var f = super.visitFile(file, ctx);
            var content = f.getContent();
            return f.withContent(
                    ListUtils.map(content, (i, c) -> (isRemovable(content, i) || ownsRemovedEntry(content, i)) ? null : c));
        }

        private boolean isRemovable(List<Properties.Content> content, int index) {
            return (index < content.size())
                    && (content.get(index) instanceof Properties.Entry entry)
                    && references.isOnlyUsedByMatchingVersions(entry.getKey());
        }

        // Same rule as the Maven recipe: a comment heads a group of entries up to the next blank line or comment,
        // so it is only dropped together with the group's last entry.
        private boolean ownsRemovedEntry(List<Properties.Content> content, int index) {
            var next = index + 1;
            return (content.get(index) instanceof Properties.Comment)
                    && isRemovable(content, next)
                    && (newlines(content.get(next)) <= 1)
                    && ((next + 1 == content.size()) || isGroupBoundary(content.get(next + 1)));
        }

        private static boolean isGroupBoundary(Properties.Content content) {
            return (content instanceof Properties.Comment) || (newlines(content) > 1);
        }

        private static long newlines(Properties.Content content) {
            return content.getPrefix()
                    .chars()
                    .filter(c -> c == '\n')
                    .count();
        }
    }

    // GradleDependency.removeVersion() covers 'g:a:v', ("g", "a", v) and map notation, but not "g:a:${v}", "g:a:$v" or "g:a:" + v.
    private static J.MethodInvocation withoutVersion(GradleDependency dependency) {
        var m = dependency.getTree();
        var removed = dependency.removeVersion().getTree();
        return (removed != m)
                ? removed
                : interpolatedCoordinates(m.getArguments().get(0))
                        .map(literal -> m.withArguments(ListUtils.mapFirst(m.getArguments(), argument -> literal)))
                        .orElse(m);
    }

    private static Optional<Expression> interpolatedCoordinates(Expression argument) {
        if ((argument instanceof G.GString gString) && (gString.getStrings().size() == 2)
                && (gString.getStrings().get(1) instanceof G.GString.Value)) {
            return coordinatesPrefix(gString.getStrings().get(0))
                    .map(value -> stringLiteral(gString.getPrefix(), gString.getMarkers(), value, gString.getDelimiter()));
        }
        if ((argument instanceof K.StringTemplate template) && (template.getStrings().size() == 2)
                && (template.getStrings().get(1) instanceof K.StringTemplate.Expression)) {
            return coordinatesPrefix(template.getStrings().get(0)).map(
                    value -> stringLiteral(template.getPrefix(), template.getMarkers(), value, template.getDelimiter()));
        }
        if ((argument instanceof J.Binary binary) && (binary.getOperator() == J.Binary.Type.Addition)
                && (binary.getLeft() instanceof J.Literal left)) {
            return coordinatesPrefix(left).map(value -> stringLiteral(binary.getPrefix(), binary.getMarkers(), value,
                    left.getValueSource().substring(0, 1)));
        }
        return Optional.empty();
    }

    // "group:artifact:" followed by the version
    private static Optional<String> coordinatesPrefix(J part) {
        return Optional.of(part)
                .filter(J.Literal.class::isInstance)
                .map(J.Literal.class::cast)
                .map(J.Literal::getValue)
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .filter(value -> value.endsWith(":") && (value.chars().filter(c -> c == ':').count() == 2))
                .map(value -> value.substring(0, value.length() - 1));
    }

    private static J.Literal stringLiteral(Space prefix, Markers markers, String value, String delimiter) {
        return new J.Literal(Tree.randomId(), prefix, markers, value, delimiter + value + delimiter, null,
                JavaType.Primitive.String);
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof RemoveGradleDependencyVersions other)
                && Objects.equals(groupId, other.groupId)
                && Objects.equals(artifactIdPattern, other.artifactIdPattern);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactIdPattern);
    }
}
