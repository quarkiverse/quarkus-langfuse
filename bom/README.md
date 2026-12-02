# Quarkus AI Telemetry BOM

`quarkus-ai-telemetry-bom` (packaging `pom`) manages the versions of every published Quarkus AI Telemetry artifact. Import it in your own build so that the provider extensions you use stay on matching versions.

Part of [Quarkus AI Telemetry](../README.md).

## Why it exists

The BOM is deliberately parentless. Importing it only manages this project's artifacts and never inherits `dependencyManagement` or properties from a parent POM.

## What it contains

Only published artifacts are listed: the runtime and deployment artifacts of each provider (today `quarkus-ai-telemetry-langfuse` and `quarkus-ai-telemetry-langfuse-deployment`). Modules that are embedded in the runtime or deployment JAR set `maven.deploy.skip` and stay out of the BOM.

When you [add a provider](../docs/modules/ROOT/pages/adding-a-provider.adoc), add its published artifacts here.

## Usage

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.quarkiverse.aitelemetry</groupId>
            <artifactId>quarkus-ai-telemetry-bom</artifactId>
            <version>${quarkus-ai-telemetry.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Build

```shell
./mvnw -pl bom install
```
