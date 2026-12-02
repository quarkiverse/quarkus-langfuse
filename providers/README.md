# Providers

`quarkus-ai-telemetry-providers-parent` (packaging `pom`) aggregates one module per observability provider.

Part of [Quarkus AI Telemetry](../README.md).

## Why it exists

Every provider is a self-contained set of modules (runtime, deployment and any provider-specific helpers) with its own README, CONTEXT.md and documentation. This aggregator keeps them under one parent so a provider can be added without touching another provider's modules. See [Adding a Provider](../docs/modules/ROOT/pages/adding-a-provider.adoc).

## Providers

| Module | Status | Purpose |
|--------|--------|---------|
| [`langfuse`](langfuse/README.md) | Available | Integrates [Langfuse](https://langfuse.com) |

## Build

```shell
./mvnw -pl providers -am install -DskipTests
```
