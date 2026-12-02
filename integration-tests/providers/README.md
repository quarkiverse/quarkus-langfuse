# Provider Integration Tests

`quarkus-ai-telemetry-integration-tests-providers` (packaging `pom`) groups the integration tests by provider.

Part of the [integration tests](../README.md).

## Why it exists

Each provider owns an `integration-tests/providers/<provider>` folder, mirroring `providers/<provider>`, so adding a provider never touches another provider's tests.

## Contents

| Module | Purpose |
|--------|---------|
| [`langfuse`](langfuse/README.md) | Integration tests of the [Langfuse provider](../../providers/langfuse/README.md) |

## Build

```shell
./mvnw -pl integration-tests/providers -am verify
```
