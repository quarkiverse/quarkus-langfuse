# Langfuse Integration Tests

`quarkus-ai-telemetry-integration-tests-langfuse` (packaging `pom`) is the parent of the Langfuse integration test applications. It holds their shared dependencies and build configuration.

Part of the [provider integration tests](../README.md). Tests the [Langfuse provider](../../../providers/langfuse/README.md).

## Why it exists

The extension behaves differently depending on what is on the classpath (OpenTelemetry, LangChain4j), so each combination is a separate Quarkus application:

| Module | Classpath | Purpose |
|--------|-----------|---------|
| [`api`](api/README.md) | OpenTelemetry and LangChain4j | The Langfuse API and operations against a real Langfuse (Dev Services) |
| [`otel-no-lc4j`](otel-no-lc4j/README.md) | OpenTelemetry, no LangChain4j | Span export without LangChain4j |
| [`no-otel-no-lc4j`](no-otel-no-lc4j/README.md) | Neither | The extension without optional integrations |

## Shared configuration

The parent declares the common test dependencies (`quarkus-junit`, REST Assured, AssertJ, Awaitility, WireMock and the Langfuse Testcontainers module) and the Failsafe configuration for native tests.

`skipITs` is `true` by default. The `native` profile, activated by `-Dnative`, sets `quarkus.native.enabled=true` and `skipITs=false`, so the `*IT` tests run against the native executable.

## Build

Tests in the `api` module start a full Langfuse stack through Testcontainers, so a container runtime must be available.

```shell
./mvnw -pl integration-tests/providers/langfuse -am verify
./mvnw -pl integration-tests/providers/langfuse -am verify -Pnative
```
