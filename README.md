[![Version](https://img.shields.io/maven-central/v/io.quarkiverse.aitelemetry/quarkus-ai-telemetry-bom?logo=apache-maven&style=flat-square)](https://central.sonatype.com/artifact/io.quarkiverse.aitelemetry/quarkus-ai-telemetry-bom)

<!-- ALL-CONTRIBUTORS-BADGE:START - Do not remove or modify this section -->
[![All Contributors](https://img.shields.io/badge/all_contributors-3-orange.svg?style=flat-square)](#contributors-)
<!-- ALL-CONTRIBUTORS-BADGE:END -->

# Quarkus AI Telemetry

Quarkus extensions for AI observability, tracing and evaluation. Each observability platform is a *provider*: one extension, one set of configuration properties and one documentation section per platform.

## Providers

| Provider                        | Status    | Artifact                                                  | Documentation                                                                                                                              |
|---------------------------------|-----------|-----------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------|
| [Langfuse](providers/langfuse/README.md) | Available | `io.quarkiverse.aitelemetry:quarkus-ai-telemetry-langfuse` | [Docs](https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/langfuse/index.html) |
| [LangSmith](https://www.langchain.com/langsmith) | Planned | Not available yet | Not available yet |
| [Arize](https://arize.com)      | Planned   | Not available yet                                         | Not available yet                                                                                                                          |

## Shared Concepts

- **OpenTelemetry export** - When `quarkus-opentelemetry` is on the classpath, a provider exports AI-related spans that follow the [OpenTelemetry GenAI semantic conventions](https://opentelemetry.io/docs/specs/semconv/gen-ai/gen-ai-spans/) to its platform.
- **Quarkus LangChain4j integration** - When `quarkus-langchain4j` is also on the classpath, a provider enables the prompt tracing it needs.
- **DevServices** - In dev and test mode, a provider can start a local instance of its platform and configure itself to use it.
- **Dev UI** - A provider can contribute a Dev UI card linking to its platform's dashboard.
- **Configuration prefix** - All provider configuration lives under `quarkus.ai-telemetry.<provider>.*`.

## Installation

Import the `quarkus-ai-telemetry-bom` to manage the versions of every provider artifact, then add the extension of the provider you want. See the provider's README for the exact dependency and its configuration, for example [Langfuse](providers/langfuse/README.md#installation).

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

## Migrating from `quarkus-langfuse`

The project was renamed from `quarkus-langfuse`. Releases up to 0.10.0 were published under the old coordinates, configuration prefix and Java packages. An [OpenRewrite recipe](migration/README.md) migrates a project in one run; see [Migrating from quarkus-langfuse](https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/langfuse/migrating-from-quarkus-langfuse.html) for the commands, the limits and the manual steps.

## Documentation

- [Documentation](https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/index.html), including [Adding a Provider](https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/adding-a-provider.html)
- [CONTEXT.md](CONTEXT.md) for the project's design context
- Every Maven module has its own README; start with [`providers`](providers/README.md)

## Contributors ✨

Thanks goes to these wonderful people ([emoji key](https://allcontributors.org/docs/en/emoji-key)):

<!-- ALL-CONTRIBUTORS-LIST:START - Do not remove or modify this section -->
<!-- prettier-ignore-start -->
<!-- markdownlint-disable -->
<table>
  <tbody>
    <tr>
      <td align="center" valign="top" width="14.28%"><a href="https://developers.redhat.com/author/eric-deandrea"><img src="https://avatars.githubusercontent.com/u/363447?v=4?s=100" width="100px;" alt="Eric Deandrea"/><br /><sub><b>Eric Deandrea</b></sub></a><br /><a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=edeandrea" title="Code">💻</a> <a href="#maintenance-edeandrea" title="Maintenance">🚧</a> <a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=edeandrea" title="Tests">⚠️</a> <a href="#ideas-edeandrea" title="Ideas, Planning, & Feedback">🤔</a> <a href="#content-edeandrea" title="Content">🖋</a> <a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=edeandrea" title="Documentation">📖</a></td>
      <td align="center" valign="top" width="14.28%"><a href="http://bill.burkecentral.com"><img src="https://avatars.githubusercontent.com/u/704239?v=4?s=100" width="100px;" alt="Bill Burke"/><br /><sub><b>Bill Burke</b></sub></a><br /><a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=patriot1burke" title="Code">💻</a> <a href="#maintenance-patriot1burke" title="Maintenance">🚧</a> <a href="#content-patriot1burke" title="Content">🖋</a> <a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=patriot1burke" title="Documentation">📖</a> <a href="#ideas-patriot1burke" title="Ideas, Planning, & Feedback">🤔</a></td>
      <td align="center" valign="top" width="14.28%"><a href="http://blog.omatheusmesmo.dev"><img src="https://avatars.githubusercontent.com/u/99829531?v=4?s=100" width="100px;" alt="Matheus Oliveira"/><br /><sub><b>Matheus Oliveira</b></sub></a><br /><a href="https://github.com/quarkiverse/quarkus-ai-telemetry/commits?author=omatheusmesmo" title="Code">💻</a> <a href="#design-omatheusmesmo" title="Design">🎨</a> <a href="#maintenance-omatheusmesmo" title="Maintenance">🚧</a></td>
    </tr>
  </tbody>
</table>

<!-- markdownlint-restore -->
<!-- prettier-ignore-end -->

<!-- ALL-CONTRIBUTORS-LIST:END -->

This project follows the [all-contributors](https://github.com/all-contributors/all-contributors) specification. Contributions of any kind welcome!
