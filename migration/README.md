# Migration

`quarkus-ai-telemetry-migration` is an [OpenRewrite](https://docs.openrewrite.org) recipe module that migrates a project from `io.quarkiverse.langfuse:quarkus-langfuse` (0.10.0 and earlier) to the renamed Quarkus AI Telemetry artifacts.

Part of [Quarkus AI Telemetry](../README.md).

## Why it exists

The project was renamed from `quarkus-langfuse`, which changed the Maven coordinates, the configuration prefix and the Java packages. This module ships the entry-point recipe `io.quarkiverse.aitelemetry.migration.MigrateFromQuarkusLangfuse` so users can apply the whole change in one run instead of by hand. See [#201](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/201).

It is not a Quarkus extension, and it is not part of the BOM.

## Status

In progress. The entry-point recipe `MigrateFromQuarkusLangfuse` composes all the migration steps, in this order: `MigrateMavenDependencies` (Maven coordinates and the BOM import), `MigrateGradleDependencies` (Gradle coordinates, the platform BOM and version catalogs), `MigrateConfigKeys` and `MigrateEnvVars` (configuration), `MigratePackages` (Java and Kotlin packages) and `MigrateConfigKeyLiterals` (config keys in Java and Kotlin string literals). `MigrateConfigKeyLiterals` has to stay last: it is a text replacement, so a package change after it would skip the Java and Kotlin files. How users run the recipe is still to be documented.

## Versioning

Released at the same version as the other artifacts. The recipe imports `quarkus-ai-telemetry-bom` at its own project version, so that version must exist.

## Build

The module must build after `bom` and `providers`. Its tests resolve the BOM and the extension at the project version from the local repository, so they need `install`, not `verify`, on those modules first:

```shell
./mvnw -pl migration -am install
```
