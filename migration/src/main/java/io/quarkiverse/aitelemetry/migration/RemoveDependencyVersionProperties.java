package io.quarkiverse.aitelemetry.migration;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.SourceFile;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.StringUtils;
import org.openrewrite.xml.RemoveContentVisitor;
import org.openrewrite.xml.XPathMatcher;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

/**
 * Removes Maven properties whose only references are the versions of the given dependencies.
 * <p>
 * The scan runs on the files as they were before any edit of the run, and counts the references the run is about to drop
 * (the matching dependencies' versions) separately from all other references. A property referenced only by those versions
 * is removed in the same run, unlike {@code RemoveUnusedProperties}, which sees the references that are still there.
 */
public class RemoveDependencyVersionProperties extends ScanningRecipe<RemoveDependencyVersionProperties.References> {
    private static final Pattern PROPERTY_REFERENCE = Pattern.compile("\\$\\{([^}]+)}");
    private static final XPathMatcher PROJECT_PROPERTY = new XPathMatcher("/project/properties/*");
    private static final XPathMatcher PROFILE_PROPERTY = new XPathMatcher("/project/profiles/profile/properties/*");

    @Option(displayName = "Group ID", description = "Group ID of the dependencies whose version properties are removed.", example = "io.quarkiverse.langfuse")
    private final String groupId;

    @Option(displayName = "Artifact ID pattern", description = "Glob for the artifact IDs.", example = "quarkus-langfuse*")
    private final String artifactIdPattern;

    /**
     * @param groupId groupId of the dependencies whose version properties are removed
     * @param artifactIdPattern glob for the artifactIds of those dependencies
     */
    public RemoveDependencyVersionProperties(String groupId, String artifactIdPattern) {
        this.groupId = groupId;
        this.artifactIdPattern = artifactIdPattern;
    }

    /** @return groupId of the dependencies whose version properties are removed */
    public String getGroupId() {
        return groupId;
    }

    /** @return glob for the artifactIds of those dependencies */
    public String getArtifactIdPattern() {
        return artifactIdPattern;
    }

    @Override
    public String getDisplayName() {
        return "Remove version properties only used by given dependencies";
    }

    @Override
    public String getDescription() {
        return "Removes Maven properties referenced only as the version of the matching dependencies, in the same run that drops those versions.";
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
                if (tree instanceof SourceFile sourceFile) {
                    var matcher = PROPERTY_REFERENCE.matcher(sourceFile.printAll());
                    while (matcher.find()) {
                        references.all.merge(matcher.group(1), 1, Integer::sum);
                    }
                    if ((sourceFile instanceof Xml.Document document) && isPom(document)) {
                        new MatchingVersionScanner(references).visit(document, ctx);
                    }
                }
                return tree;
            }
        };
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor(References references) {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Document visitDocument(Xml.Document document, ExecutionContext ctx) {
                return isPom(document) ? super.visitDocument(document, ctx) : document;
            }

            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {
                var isProperty = PROJECT_PROPERTY.matches(getCursor()) || PROFILE_PROPERTY.matches(getCursor());
                if (isProperty && references.isOnlyUsedByMatchingVersions(tag.getName())) {
                    doAfterVisit(new RemoveContentVisitor<>(tag, true, ownsPrecedingComment(tag)));
                }
                return super.visitTag(tag, ctx);
            }

            // A comment heads a group of properties up to the next blank line or comment; only drop it if this property is the group's last.
            private boolean ownsPrecedingComment(Xml.Tag tag) {
                var siblings = getCursor().getParentTreeCursor().<Xml.Tag> getValue().getContent();
                var next = siblings.indexOf(tag) + 1;
                return (next == siblings.size()) || isGroupBoundary(siblings.get(next));
            }

            private boolean isGroupBoundary(Content content) {
                return !(content instanceof Xml.Tag next) || next.getPrefix().chars().filter(c -> c == '\n').count() > 1;
            }
        };
    }

    private static boolean isPom(Xml.Document document) {
        return document.getSourcePath().getFileName().toString().equals("pom.xml");
    }

    private final class MatchingVersionScanner extends XmlIsoVisitor<ExecutionContext> {
        private final References references;

        private MatchingVersionScanner(References references) {
            this.references = references;
        }

        @Override
        public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {
            if ("dependency".equals(tag.getName()) && isMatching(tag)) {
                tag.getChildValue("version")
                        .map(PROPERTY_REFERENCE::matcher)
                        .ifPresent(matcher -> {
                            while (matcher.find()) {
                                references.fromMatchingVersions.merge(matcher.group(1), 1, Integer::sum);
                            }
                        });
            }
            return super.visitTag(tag, ctx);
        }

        private boolean isMatching(Xml.Tag dependency) {
            return dependency.getChildValue("groupId").filter(groupId::equals).isPresent()
                    && dependency.getChildValue("artifactId")
                            .filter(artifactId -> StringUtils.matchesGlob(artifactId, artifactIdPattern))
                            .isPresent();
        }
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof RemoveDependencyVersionProperties other)
                && Objects.equals(groupId, other.groupId)
                && Objects.equals(artifactIdPattern, other.artifactIdPattern);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupId, artifactIdPattern);
    }
}
