# Integration Tests

`quarkus-ai-telemetry-integration-tests` (packaging `pom`) aggregates the integration tests of every provider.

Part of [Quarkus AI Telemetry](../README.md).

## Why it exists

Extensions are only verified end to end in a real Quarkus application, in JVM and native mode. Keeping the tests in separate applications, outside the provider modules, keeps test-only dependencies off the extension's classpath. The module is part of the `it` profile, which is active unless `performRelease` is `true`.

## Contents

| Module | Purpose |
|--------|---------|
| [`providers`](providers/README.md) | Integration tests, grouped by provider |

## Build

```shell
./mvnw -pl integration-tests -am verify
```

Integration tests (`*IT`) run only in the native build (`-Pnative`); see the provider's integration test README for details.
