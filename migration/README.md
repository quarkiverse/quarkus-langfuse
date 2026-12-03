# Migration

`quarkus-ai-telemetry-migration` is an [OpenRewrite](https://docs.openrewrite.org) recipe module that migrates a project from `io.quarkiverse.langfuse:quarkus-langfuse` (0.10.0 and earlier) to the renamed Quarkus AI Telemetry artifacts.

Part of [Quarkus AI Telemetry](../README.md).

## Why it exists

The project was renamed from `quarkus-langfuse`, which changed the Maven coordinates, the configuration prefix and the Java packages. This module ships the entry-point recipe `io.quarkiverse.aitelemetry.migration.MigrateFromQuarkusLangfuse` so users can apply the whole change in one run instead of by hand. See [#201](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/201).

It is not a Quarkus extension, and it is not part of the BOM.

## Status

In progress. The entry-point recipe `MigrateFromQuarkusLangfuse` composes all the migration steps, in this order: `MigrateMavenDependencies` (Maven coordinates and the BOM import), `MigrateGradleDependencies` (Gradle coordinates, the platform BOM and version catalogs), `MigrateConfigKeys` and `MigrateEnvVars` (configuration), `MigratePackages` (Java and Kotlin packages) and `MigrateConfigKeyLiterals` (config keys in Java and Kotlin string literals). `MigrateConfigKeyLiterals` stays last: it is a text replacement, so the type-aware package change would skip the Java and Kotlin files if it ran after it.

## Usage

Run the recipe with the OpenRewrite build plugin, from a clean working tree:

```shell
mvn org.openrewrite.maven:rewrite-maven-plugin:6.46.1:run \
  -Drewrite.recipeArtifactCoordinates=io.quarkiverse.aitelemetry:quarkus-ai-telemetry-migration:<version> \
  -Drewrite.activeRecipes=io.quarkiverse.aitelemetry.migration.MigrateFromQuarkusLangfuse
```

`quarkus update` does not find this recipe: the extension registry lists the old coordinates only up to 0.10.0. The Gradle init script, what the recipe changes, its limits and the manual steps are in [Migrating from quarkus-langfuse](https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/langfuse/migrating-from-quarkus-langfuse.html).

## Versioning

Released at the same version as the other artifacts. The recipe imports `quarkus-ai-telemetry-bom` at its own project version, so that version must exist.

## Build

The module must build after `bom` and `providers`. Its tests resolve the BOM and the extension at the project version from the local repository, so they need `install`, not `verify`, on those modules first:

```shell
./mvnw -pl migration -am install
```
