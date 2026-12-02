# Langfuse OTel Without LangChain4j Integration Tests

`quarkus-ai-telemetry-integration-tests-langfuse-otel-no-lc4j` is a Quarkus application with `quarkus-opentelemetry` on the classpath and `quarkus-langchain4j` absent.

Part of the [Langfuse integration tests](../README.md).

## Why it exists

The OpenTelemetry integration activates only when `quarkus-opentelemetry` is present, and the LangChain4j integration only when `quarkus-langchain4j` is present. This module verifies the first without the second.

## What it contains

- `OtelExportResource`, a small REST endpoint that produces spans
- `LangfuseOtelBeansTest`, which asserts the span processor and the Langfuse client and API beans exist and that the LangChain4j tracing properties are not set
- `LangfuseOtelExportIT`, which asserts spans are exported to a stubbed Langfuse
- Dev Services disabled, with a fixed `base-url` and keys, so no containers are needed

## Build

```shell
./mvnw -pl integration-tests/providers/langfuse/otel-no-lc4j -am verify
./mvnw -pl integration-tests/providers/langfuse/otel-no-lc4j -am verify -Pnative
```

`LangfuseOtelExportIT` runs only with the `native` profile.
