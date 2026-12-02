# Langfuse Deployment

`quarkus-ai-telemetry-langfuse-deployment` is the build-time (deployment) module of the Langfuse extension.

Part of the [Langfuse provider](../README.md).

## Why it exists

Quarkus extensions do their build-time work in a separate deployment module so that it stays out of the application's runtime classpath. The [runtime module](../runtime/README.md) names this artifact as its `deployment` in the extension metadata.

## What it contains

- `LangfuseProcessor`, the `@BuildStep` class that registers the synthetic CDI beans, the ServiceLoader provider for native image, LangChain4j support and the OpenTelemetry span export configuration
- Build-time configuration in `io.quarkiverse.aitelemetry.langfuse.deployment.config`
- Dev Services in `...deployment.devservices`, which start the Langfuse stack and configure the extension to use it
- The Dev UI card in `...deployment.devui`
- Extension tests under `src/test`, which use WireMock and the Quarkus extension test framework

The classes of the [testcontainers](../testcontainers/README.md) module are unpacked into this module's JAR during `prepare-package`.

## How it relates

Published to Maven Central and managed by the [BOM](../../../bom/README.md). It depends on the runtime, client and testcontainers modules.

## Build

```shell
./mvnw -pl providers/langfuse/deployment -am install
```

Some tests start containers through Testcontainers, so a container runtime must be available.
