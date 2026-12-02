# Langfuse API Integration Tests

`quarkus-ai-telemetry-integration-tests-langfuse-api` is a Quarkus application that tests the Langfuse API and operations layers against a real Langfuse server.

Part of the [Langfuse integration tests](../README.md).

## Why it exists

The generated client and the hand-written operations must work against the real Langfuse API, not only against stubs. This module runs the extension with Dev Services enabled, so Testcontainers starts a complete Langfuse stack.

## What it contains

- Tests in `io.quarkiverse.aitelemetry.langfuse.it` for the API groups and the `LangfuseOperations` layer (sync and async), including cursor traversal, deletion and concurrency
- OpenTelemetry and LangChain4j (`quarkus-langchain4j-openai`) on the classpath, with the OpenAI endpoint stubbed through WireMock (`src/test/resources/wiremock`), to verify spans reach Langfuse
- `src/main/resources/application.properties`, which turns on request/response logging and `always_on` trace sampling

## Build

A container runtime (Podman or Docker) is required.

```shell
./mvnw -pl integration-tests/providers/langfuse/api -am verify
```
