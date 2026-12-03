package io.quarkiverse.aitelemetry.migration;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.xml.XPathMatcher;
import org.openrewrite.xml.XmlIsoVisitor;
import org.openrewrite.xml.tree.Content;
import org.openrewrite.xml.tree.Xml;

/**
 * Moves a BOM import so it comes after every other BOM import in the project's {@code dependencyManagement}. Maven lets the
 * first import win when two BOMs manage the same artifact, so being last means the other BOMs (Quarkus) keep precedence.
 * {@code AddManagedDependency} always inserts in sorted order and can't do this itself.
 */
public class MoveBomImportLast extends Recipe {
    private static final XPathMatcher MANAGED_DEPENDENCIES = new XPathMatcher("/project/dependencyManagement/dependencies");

    @Option(displayName = "Group", description = "The BOM's groupId.", example = "io.quarkiverse.aitelemetry")
    private final String groupId;

    @Option(displayName = "Artifact", description = "The BOM's artifactId.", example = "quarkus-ai-telemetry-bom")
    private final String artifactId;

    /**
     * @param groupId the BOM's groupId
     * @param artifactId the BOM's artifactId
     */
    public MoveBomImportLast(String groupId, String artifactId) {
        this.groupId = groupId;
        this.artifactId = artifactId;
    }

    /** @return the BOM's groupId */
    public String getGroupId() {
        return groupId;
    }

    /** @return the BOM's artifactId */
    public String getArtifactId() {
        return artifactId;
    }

    @Override
    public String getDisplayName() {
        return "Move a BOM import after the other BOM imports";
    }

    @Override
    public String getDescription() {
        return "Moves the given BOM import after every other import-scoped entry in the project's dependencyManagement, so the other BOMs keep precedence.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new XmlIsoVisitor<>() {
            @Override
            public Xml.Tag visitTag(Xml.Tag tag, ExecutionContext ctx) {
                var t = super.visitTag(tag, ctx);
                return (MANAGED_DEPENDENCIES.matches(getCursor()) && (t.getContent() != null))
                        ? reorder(t.getContent()).map(t::withContent).orElse(t)
                        : t;
            }
        };
    }

    private Optional<List<Content>> reorder(List<? extends Content> content) {
        var bom = IntStream.range(0, content.size())
                .filter(i -> isImport(content.get(i)) && isTarget(content.get(i)))
                .findFirst();
        var lastOtherImport = IntStream.range(0, content.size())
                .filter(i -> isImport(content.get(i)) && !isTarget(content.get(i)))
                .reduce((first, second) -> second);
        var isOutOfOrder = bom.isPresent() && lastOtherImport.isPresent() && (bom.getAsInt() < lastOtherImport.getAsInt());
        return isOutOfOrder ? Optional.of(moveAfter(content, bom.getAsInt(), lastOtherImport.getAsInt())) : Optional.empty();
    }

    private static List<Content> moveAfter(List<? extends Content> content, int from, int after) {
        return Stream.of(
                content.subList(0, from),
                content.subList(from + 1, after + 1),
                List.of(content.get(from)),
                content.subList(after + 1, content.size()))
                .<Content> flatMap(List::stream)
                .toList();
    }

    private static boolean isImport(Content content) {
        return (content instanceof Xml.Tag tag)
                && "dependency".equals(tag.getName())
                && tag.getChildValue("scope").filter("import"::equals).isPresent();
    }

    private boolean isTarget(Content content) {
        var tag = (Xml.Tag) content;
        return tag.getChildValue("groupId").filter(groupId::equals).isPresent()
                && tag.getChildValue("artifactId").filter(artifactId::equals).isPresent();
    }
}
