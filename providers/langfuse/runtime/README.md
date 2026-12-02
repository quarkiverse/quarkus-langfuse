# Langfuse Runtime

`quarkus-ai-telemetry-langfuse` is the Quarkus extension runtime artifact of the Langfuse provider. It is the dependency applications add.

Part of the [Langfuse provider](../README.md).

## Why it exists

Quarkus splits an extension into a runtime module (code that runs in the application) and a [deployment module](../deployment/README.md) (build-time processing). This is the runtime half.

## What it contains

- Configuration in `io.quarkiverse.aitelemetry.langfuse.config` (prefix `quarkus.ai-telemetry.langfuse`)
- CDI bean creators in `io.quarkiverse.aitelemetry.langfuse.runtime` for `LangfuseApi` and the Quarkus Langfuse clients, and the Quarkus HTTP client in `io.quarkiverse.aitelemetry.langfuse.client`
- The higher-level `LangfuseOperations` / `AsyncLangfuseOperations` API in `io.quarkiverse.aitelemetry.langfuse.api`
- OpenTelemetry span export in `io.quarkiverse.aitelemetry.langfuse.runtime.otel`, LangChain4j support in `...runtime.langchain4j` and the Jackson mixin in `...runtime.jackson`
- `META-INF/quarkus-extension.yaml`, the extension descriptor, whose `guide` points at the [Langfuse documentation](../../../docs/modules/ROOT/pages/langfuse/index.adoc)

The compiled classes of the [client](../client/README.md) module are unpacked into this module's JAR during `prepare-package`.

## How it relates

Published to Maven Central and managed by the [BOM](../../../bom/README.md). The deployment module depends on it.

## Build

```shell
./mvnw -pl providers/langfuse/runtime -am install
```
