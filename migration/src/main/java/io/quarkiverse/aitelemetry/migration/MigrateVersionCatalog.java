package io.quarkiverse.aitelemetry.migration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.openrewrite.Cursor;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Option;
import org.openrewrite.ScanningRecipe;
import org.openrewrite.Tree;
import org.openrewrite.TreeVisitor;
import org.openrewrite.internal.ListUtils;
import org.openrewrite.toml.TomlIsoVisitor;
import org.openrewrite.toml.tree.Toml;
import org.openrewrite.toml.tree.TomlKey;
import org.openrewrite.toml.tree.TomlType;

/**
 * Moves Gradle version-catalog libraries ({@code *.versions.toml}) to new coordinates and a new version.
 * <p>
 * Handles {@code "g:a:v"} strings, {@code module = "g:a"} and {@code group}/{@code name} entries, inline and
 * {@code [libraries.alias]} tables, and {@code version}, {@code version.ref} and {@code version = { … }} forms. A
 * {@code [versions]} entry is updated in place when only migrated libraries reference it; otherwise the migrated libraries get
 * an inline version and the shared entry is left alone. Aliases are kept, so {@code libs.*} accessors in build files still
 * work.
 */
public class MigrateVersionCatalog extends ScanningRecipe<MigrateVersionCatalog.VersionRefs> {

    @Option(displayName = "Old group ID", example = "io.quarkiverse.langfuse")
    private final String oldGroupId;

    @Option(displayName = "Old artifact ID prefix", description = "Matches this artifact ID and any artifact ID starting with it followed by '-'.", example = "quarkus-langfuse")
    private final String oldArtifactIdPrefix;

    @Option(displayName = "New group ID", example = "io.quarkiverse.aitelemetry")
    private final String newGroupId;

    @Option(displayName = "New artifact ID prefix", example = "quarkus-ai-telemetry-langfuse")
    private final String newArtifactIdPrefix;

    @Option(displayName = "New version", example = "1.0.0")
    private final String newVersion;

    /**
     * Creates the recipe.
     *
     * @param oldGroupId group ID of the libraries to migrate
     * @param oldArtifactIdPrefix artifact ID of the libraries to migrate; also matches IDs starting with it followed by
     *        {@code -}
     * @param newGroupId group ID the libraries move to
     * @param newArtifactIdPrefix artifact ID prefix that replaces {@code oldArtifactIdPrefix}
     * @param newVersion version the migrated libraries get
     */
    public MigrateVersionCatalog(String oldGroupId, String oldArtifactIdPrefix, String newGroupId, String newArtifactIdPrefix,
            String newVersion) {
        this.oldGroupId = oldGroupId;
        this.oldArtifactIdPrefix = oldArtifactIdPrefix;
        this.newGroupId = newGroupId;
        this.newArtifactIdPrefix = newArtifactIdPrefix;
        this.newVersion = newVersion;
    }

    /**
     * Returns the group ID of the libraries to migrate.
     *
     * @return the old group ID
     */
    public String getOldGroupId() {
        return oldGroupId;
    }

    /**
     * Returns the artifact ID prefix of the libraries to migrate.
     *
     * @return the old artifact ID prefix
     */
    public String getOldArtifactIdPrefix() {
        return oldArtifactIdPrefix;
    }

    /**
     * Returns the group ID the libraries move to.
     *
     * @return the new group ID
     */
    public String getNewGroupId() {
        return newGroupId;
    }

    /**
     * Returns the artifact ID prefix that replaces the old one.
     *
     * @return the new artifact ID prefix
     */
    public String getNewArtifactIdPrefix() {
        return newArtifactIdPrefix;
    }

    /**
     * Returns the version the migrated libraries get.
     *
     * @return the new version
     */
    public String getNewVersion() {
        return newVersion;
    }

    @Override
    public String getDisplayName() {
        return "Migrate version-catalog libraries to new coordinates";
    }

    @Override
    public String getDescription() {
        return "Changes the group, artifact and version of matching libraries in Gradle version catalogs.";
    }

    /** Per catalog file: every version.ref key, and the keys referenced by anything that is not a migrated library. */
    static final class VersionRefs {
        final Map<String, Set<String>> referencedByOthers = new HashMap<>();
        final Map<String, Set<String>> referencedByMigrated = new HashMap<>();

        boolean isOwnedByMigrated(String catalog, String key) {
            return referencedByMigrated.getOrDefault(catalog, Set.of()).contains(key)
                    && !referencedByOthers.getOrDefault(catalog, Set.of()).contains(key);
        }
    }

    @Override
    public VersionRefs getInitialValue(ExecutionContext ctx) {
        return new VersionRefs();
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getScanner(VersionRefs refs) {
        return new TomlIsoVisitor<>() {
            @Override
            public Toml.Document visitDocument(Toml.Document document, ExecutionContext ctx) {
                return isCatalog(document) ? super.visitDocument(document, ctx) : document;
            }

            // Any table holding a version.ref / version = { ref } (libraries, plugins); [versions] itself holds none.
            @Override
            public Toml.Table visitTable(Toml.Table table, ExecutionContext ctx) {
                var catalog = catalog(getCursor());
                versionRef(table.getValues())
                        .ifPresent(key -> (isMigrated(table.getValues()) ? refs.referencedByMigrated : refs.referencedByOthers)
                                .computeIfAbsent(catalog, c -> new HashSet<>())
                                .add(key));
                return super.visitTable(table, ctx);
            }
        };
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor(VersionRefs refs) {
        return new TomlIsoVisitor<>() {
            @Override
            public Toml.Document visitDocument(Toml.Document document, ExecutionContext ctx) {
                return isCatalog(document) ? super.visitDocument(document, ctx) : document;
            }

            @Override
            public Toml.Table visitTable(Toml.Table table, ExecutionContext ctx) {
                var t = super.visitTable(table, ctx);
                var catalog = catalog(getCursor());
                return isMigrated(t.getValues())
                        ? t.withValues(ListUtils.map(t.getValues(), value -> migrateEntry(value, catalog, refs)))
                        : ("versions".equals(tableName(t))
                                ? t.withValues(ListUtils.map(t.getValues(), value -> migrateVersion(value, catalog, refs)))
                                : t);
            }

            // libraries: alias = "g:a:v"
            @Override
            public Toml.KeyValue visitKeyValue(Toml.KeyValue keyValue, ExecutionContext ctx) {
                var kv = super.visitKeyValue(keyValue, ctx);
                var isLibrary = "libraries".equals(tableName(getCursor().getParentTreeCursor().getValue()));
                return isLibrary
                        ? stringValue(kv.getValue())
                                .flatMap(MigrateVersionCatalog.this::migratedNotation)
                                .map(notation -> kv.withValue(withString((Toml.Literal) kv.getValue(), notation)))
                                .orElse(kv)
                        : kv;
            }
        };
    }

    private Toml migrateEntry(Toml value, String catalog, VersionRefs refs) {
        return (value instanceof Toml.KeyValue kv)
                ? switch (keyName(kv)) {
                    case "module" -> stringValue(kv.getValue())
                            .flatMap(this::migratedNotation)
                            .map(module -> kv.withValue(withString((Toml.Literal) kv.getValue(), module)))
                            .orElse(kv);
                    case "group" -> kv.withValue(withString((Toml.Literal) kv.getValue(), newGroupId));
                    case "name" -> stringValue(kv.getValue())
                            .map(name -> kv.withValue(withString((Toml.Literal) kv.getValue(), newArtifactId(name))))
                            .orElse(kv);
                    case "version" -> versionRef(kv)
                            .filter(key -> refs.isOwnedByMigrated(catalog, key))
                            .map(key -> (Toml) kv)
                            .orElseGet(() -> withInlineVersion(kv));
                    case "version.ref" -> stringValue(kv.getValue())
                            .filter(key -> refs.isOwnedByMigrated(catalog, key))
                            .map(key -> (Toml) kv)
                            .orElseGet(() -> withInlineVersion(kv));
                    default -> kv;
                }
                : value;
    }

    private Toml migrateVersion(Toml value, String catalog, VersionRefs refs) {
        return ((value instanceof Toml.KeyValue kv) && refs.isOwnedByMigrated(catalog, keyName(kv))
                && (kv.getValue() instanceof Toml.Literal literal))
                        ? kv.withValue(withString(literal, newVersion))
                        : value;
    }

    private Toml.KeyValue withInlineVersion(Toml.KeyValue kv) {
        var key = (Toml.Identifier) kv.getKey();
        var literal = new Toml.Literal(Tree.randomId(), kv.getValue().getPrefix(), kv.getValue().getMarkers(),
                TomlType.Primitive.String, "\"" + newVersion + "\"", newVersion);
        return kv.withKey(key.withName("version").withSource("version")).withValue(literal);
    }

    private boolean isMigrated(List<Toml> entries) {
        var module = entry(entries, "module")
                .map(Toml.KeyValue::getValue)
                .flatMap(MigrateVersionCatalog::stringValue)
                .filter(this::isMigratedNotation);
        var groupAndName = entry(entries, "group")
                .map(Toml.KeyValue::getValue)
                .flatMap(MigrateVersionCatalog::stringValue)
                .filter(oldGroupId::equals)
                .flatMap(group -> entry(entries, "name").map(Toml.KeyValue::getValue)
                        .flatMap(MigrateVersionCatalog::stringValue))
                .filter(this::isMigratedArtifact);
        return module.isPresent() || groupAndName.isPresent();
    }

    private boolean isMigratedNotation(String notation) {
        var parts = notation.split(":");
        return (parts.length >= 2) && oldGroupId.equals(parts[0]) && isMigratedArtifact(parts[1]);
    }

    private boolean isMigratedArtifact(String artifactId) {
        return artifactId.equals(oldArtifactIdPrefix) || artifactId.startsWith(oldArtifactIdPrefix + "-");
    }

    private String newArtifactId(String artifactId) {
        return newArtifactIdPrefix + artifactId.substring(oldArtifactIdPrefix.length());
    }

    // "g:a" stays version-less; "g:a:v" gets the new version.
    private Optional<String> migratedNotation(String notation) {
        var parts = notation.split(":");
        return Optional.of(notation)
                .filter(this::isMigratedNotation)
                .map(n -> newGroupId + ":" + newArtifactId(parts[1]) + ((parts.length > 2) ? ":" + newVersion : ""));
    }

    private static Optional<String> versionRef(List<Toml> entries) {
        return entry(entries, "version.ref")
                .map(Toml.KeyValue::getValue)
                .flatMap(MigrateVersionCatalog::stringValue)
                .or(() -> entry(entries, "version").flatMap(MigrateVersionCatalog::versionRef));
    }

    // version = { ref = "k" }
    private static Optional<String> versionRef(Toml.KeyValue version) {
        return Optional.of(version.getValue())
                .filter(Toml.Table.class::isInstance)
                .map(Toml.Table.class::cast)
                .flatMap(table -> entry(table.getValues(), "ref"))
                .map(Toml.KeyValue::getValue)
                .flatMap(MigrateVersionCatalog::stringValue);
    }

    private static Optional<Toml.KeyValue> entry(List<Toml> entries, String key) {
        return entries.stream()
                .filter(Toml.KeyValue.class::isInstance)
                .map(Toml.KeyValue.class::cast)
                .filter(kv -> key.equals(keyName(kv)))
                .findFirst();
    }

    private static Optional<String> stringValue(Toml value) {
        return Optional.of(value)
                .filter(Toml.Literal.class::isInstance)
                .map(v -> ((Toml.Literal) v).getValue())
                .filter(String.class::isInstance)
                .map(String.class::cast);
    }

    private static Toml.Literal withString(Toml.Literal literal, String value) {
        var quote = literal.getSource().substring(0, 1);
        return literal.withSource(quote + value + quote).withValue(value);
    }

    private static String keyName(Toml.KeyValue kv) {
        TomlKey key = kv.getKey();
        return (key instanceof Toml.Identifier identifier) ? identifier.getName().replace(" ", "") : "";
    }

    private static String tableName(Object table) {
        return ((table instanceof Toml.Table t) && (t.getName() != null)) ? t.getName().getName() : "";
    }

    private static boolean isCatalog(Toml.Document document) {
        return document.getSourcePath().getFileName().toString().endsWith(".versions.toml");
    }

    private static String catalog(Cursor cursor) {
        return cursor.firstEnclosingOrThrow(Toml.Document.class).getSourcePath().toString();
    }

    @Override
    public boolean equals(Object o) {
        return (o instanceof MigrateVersionCatalog other)
                && Objects.equals(oldGroupId, other.oldGroupId)
                && Objects.equals(oldArtifactIdPrefix, other.oldArtifactIdPrefix)
                && Objects.equals(newGroupId, other.newGroupId)
                && Objects.equals(newArtifactIdPrefix, other.newArtifactIdPrefix)
                && Objects.equals(newVersion, other.newVersion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(oldGroupId, oldArtifactIdPrefix, newGroupId, newArtifactIdPrefix, newVersion);
    }
}
