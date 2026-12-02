# Langfuse Client

`quarkus-ai-telemetry-langfuse-client` generates the Langfuse REST API models and endpoint interfaces from the Langfuse OpenAPI specification.

Part of the [Langfuse provider](../README.md).

## Why it exists

Everything in this module is generated from [`langfuse.yml`](src/main/openapi/langfuse.yml), which is a verbatim copy of the published Langfuse spec and is never hand-edited. Keeping the generated code in its own module separates it from the hand-written extension and lets the endpoint interfaces stay free of any HTTP implementation.

## What it contains

- Models in `io.quarkiverse.aitelemetry.langfuse.api.model`, with builders and bean validation annotations
- Synchronous and asynchronous endpoint interfaces in `io.quarkiverse.aitelemetry.langfuse.api` (and per-endpoint subpackages), produced from the custom templates in `src/main/templates` and `src/main/templates-async`
- A ServiceLoader SPI, `LangfuseApiBuilderFactory` in `io.quarkiverse.aitelemetry.langfuse.api.spi`, so a framework can plug in its own HTTP client
- `src/main/openapi/update-spec.sh`, which refreshes the spec and the pinned default Dev Services images to a Langfuse release

The build uses `openapi-generator-maven-plugin` with `skipValidateSpec` enabled, because the Langfuse spec uses an OpenAPI 3.1 keyword while declaring version 3.0.1.

## How it relates

This module is not published (`maven.deploy.skip`). The extension runtime, [`quarkus-ai-telemetry-langfuse`](../runtime/README.md), unpacks its compiled classes into the runtime JAR.

## Build

```shell
./mvnw -pl providers/langfuse/client -am install
```
