# Langfuse Testcontainers

`quarkus-ai-telemetry-langfuse-testcontainers` provides a Testcontainers wrapper for running a complete Langfuse stack.

Part of the [Langfuse provider](../README.md).

## Why it exists

Dev Services (in the deployment module) and the integration tests both need a local Langfuse. This module holds the container definitions once so they share them.

## What it contains

- `io.quarkiverse.aitelemetry.langfuse.testcontainers.LangfuseContainer`, which starts Langfuse together with PostgreSQL, ClickHouse, MinIO, Redis and the Langfuse worker
- Configuration types in `io.quarkiverse.aitelemetry.langfuse.testcontainers.config` (for example `LangfuseContainerConfig`, `PostgresConfig` and `WorkerConfig`) and their default implementations

## How it relates

This module is not published (`maven.deploy.skip`). The deployment module, [`quarkus-ai-telemetry-langfuse-deployment`](../deployment/README.md), unpacks its classes into the deployment JAR for Dev Services. The [Langfuse integration tests](../../../integration-tests/providers/langfuse/README.md) depend on it directly.

## Build

```shell
./mvnw -pl providers/langfuse/testcontainers -am install
```
