# Langfuse Without OTel or LangChain4j Integration Tests

`quarkus-ai-telemetry-integration-tests-langfuse-no-otel-no-lc4j` is a Quarkus application with neither `quarkus-opentelemetry` nor `quarkus-langchain4j` on the classpath.

Part of the [Langfuse integration tests](../README.md).

## Why it exists

Both integrations are optional. This module verifies the extension still starts and provides its beans when neither is present.

## What it contains

- `LangfuseNoOtelBeansTest`, which asserts the Langfuse client and API beans exist, that `LangfuseSpanProcessor` is not loadable and that the LangChain4j tracing properties are not set
- Dev Services disabled, with a fixed `base-url` and keys, so no containers are needed

## Build

```shell
./mvnw -pl integration-tests/providers/langfuse/no-otel-no-lc4j -am verify
```
