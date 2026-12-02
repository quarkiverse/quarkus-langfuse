# Quarkus AI Telemetry — Project Context

## Purpose

`quarkus-ai-telemetry` hosts Quarkus extensions for AI observability, tracing and evaluation. Its first (and so far only) provider, `quarkus-ai-telemetry-langfuse`, integrates [Langfuse](https://langfuse.com/) — an open-source LLM observability platform — into Quarkus applications. It provides:

- A fully generated REST client against the Langfuse OpenAPI spec
- A higher-level operations API ([`LangfuseOperations`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/LangfuseOperations.java) / [`AsyncLangfuseOperations`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/AsyncLangfuseOperations.java)) built on Jakarta REST Client and Mutiny
- OpenTelemetry span export to Langfuse (when `quarkus-opentelemetry` is on the classpath)
- LangChain4j AI trace integration (when `quarkus-langchain4j` is on the classpath)
- Dev Services support (automatic Langfuse container provisioning)

## Naming

The project was renamed from `quarkus-langfuse` to `quarkus-ai-telemetry` in [#127](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/127): the repository, groupId (`io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry`), artifact names (`quarkus-langfuse*` → `quarkus-ai-telemetry-langfuse*`), config prefix (`quarkus.langfuse.*` → `quarkus.ai-telemetry.langfuse.*`), Java packages (`io.quarkiverse.langfuse.*` → `io.quarkiverse.aitelemetry.langfuse.*`) and capability (`io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry.langfuse`; the old capability is still provided, deprecated) all changed. Class names and feature names did not. Releases up to 0.10.0 were published under the old coordinates.

## Module Layout

```
quarkus-ai-telemetry-parent/
├── bom                              # quarkus-ai-telemetry-bom (parentless; manages the runtime and deployment artifacts)
├── providers/                       # quarkus-ai-telemetry-providers-parent
│   └── langfuse/                    # quarkus-ai-telemetry-langfuse-parent
│       ├── client                   # quarkus-ai-telemetry-langfuse-client: generated Langfuse API + models (from OpenAPI spec)
│       ├── testcontainers           # quarkus-ai-telemetry-langfuse-testcontainers: LangfuseContainer helper
│       ├── runtime                  # quarkus-ai-telemetry-langfuse: extension runtime (CDI beans, config, ops API)
│       └── deployment               # quarkus-ai-telemetry-langfuse-deployment: Quarkus build-time processor
├── integration-tests/               # quarkus-ai-telemetry-integration-tests
│   └── providers/                   # quarkus-ai-telemetry-integration-tests-providers
│       └── langfuse/                # quarkus-ai-telemetry-integration-tests-langfuse (shared IT config)
│           ├── api
│           ├── otel-no-lc4j
│           └── no-otel-no-lc4j
└── docs                             # Asciidoc reference docs (docs profile only)
```

### `providers/langfuse/client` — API + models

Generated from the Langfuse v4 OpenAPI spec ([`providers/langfuse/client/src/main/openapi/langfuse.yml`](providers/langfuse/client/src/main/openapi/langfuse.yml)) using openapi-generator. It produces:

- **Models**: POJOs in `io.quarkiverse.aitelemetry.langfuse.api.model` with builders, bean validation annotations, and JSPECIFY nullability markers
- **API interfaces**: Sync and async interfaces in `io.quarkiverse.aitelemetry.langfuse.api`, split into per-endpoint subpackages (for example, `scores` and `trace`)
- **ServiceLoader SPI**: [`LangfuseApiBuilderFactory`](providers/langfuse/client/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/spi/LangfuseApiBuilderFactory.java) (in `io.quarkiverse.aitelemetry.langfuse.api.spi`) so downstream frameworks can plug in their own HTTP client

The client module ([`pom.xml`](providers/langfuse/client/pom.xml)) declares **Jackson 3** (`tools.jackson.core:jackson-databind`) as a `provided` dependency, with the version managed by `quarkus-bom` so the generated models compile against the same Jackson the extension runs on. The generator is configured with `useJackson3=true`; the only `com.fasterxml.jackson` package left in the generated code is `com.fasterxml.jackson.annotation`, which Jackson 3 still uses for its annotations.

Maven builds the client as a separate module and embeds its compiled classes in the published extension runtime JAR.

### `providers/langfuse/testcontainers`

A lightweight [`LangfuseContainer`](providers/langfuse/testcontainers/src/main/java/io/quarkiverse/aitelemetry/langfuse/testcontainers/LangfuseContainer.java) Testcontainers wrapper (PostgreSQL, ClickHouse, MinIO, Redis). The extension embeds its classes in the deployment JAR for Dev Services.

### Quarkus 4 only

The extension targets a single Quarkus line. Between Quarkus 3.x and 4.x three binary-incompatible changes forced a
three-module compatibility layer (`runtime-compat-spi`, `runtime-compat-quarkus3`, `runtime-compat-quarkus4`) that
selected an implementation at build time: Jackson 2 (`com.fasterxml.jackson.*`) vs Jackson 3 (`tools.jackson.*`), the
relocation of OTel `HttpExporter` to `io.opentelemetry.exporter.otlp.internal`, and Vert.x 4 vs 5. With Quarkus 4 as
the baseline all three resolve to one answer, so the layer and its build-time detection are gone:

- the mixin is a single [`ChatMessageWithPlaceholdersMixin`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/jackson/ChatMessageWithPlaceholdersMixin.java)
  in `runtime`, indexed automatically because it lives in the extension runtime artifact
- [`LangfuseSpanProcessor`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/LangfuseSpanProcessor.java)
  builds the OTLP HTTP exporter directly (`VertxHttpSender` → `HttpExporter` → `VertxHttpSpanExporter`) instead of
  loading a factory by class name, so there is no reflective instantiation to register for native image

History of the layer, for anyone tracing why the code looked the way it did: [PR #150](https://github.com/quarkiverse/quarkus-langfuse/pull/150) (dual OTel package support), [PR #152](https://github.com/quarkiverse/quarkus-langfuse/pull/152) (module rename, Jackson 3 mixins), [issue #149](https://github.com/quarkiverse/quarkus-langfuse/issues/149) (removal).

### `providers/langfuse/runtime`

The Quarkus extension runtime ([`providers/langfuse/runtime/pom.xml`](providers/langfuse/runtime/pom.xml)). It contains:

- CDI bean factories for `LangfuseApi`, [`QuarkusLangfuseClient`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/client/QuarkusLangfuseClient.java), and async clients
- The higher-level [`LangfuseOperations`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/LangfuseOperations.java) / [`AsyncLangfuseOperations`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/AsyncLangfuseOperations.java) API (wraps the raw client with fluent builders, pagination, cursor APIs, and batch delete)
- The ArC [`BeanCreator`](https://javadoc.io/doc/io.quarkus.arc/arc/latest/io/quarkus/arc/BeanCreator.html) implementations behind the synthetic beans the deployment module registers: [`QuarkusLangfuseClientCreator`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/QuarkusLangfuseClientCreator.java), [`QuarkusLangfuseAsyncClientCreator`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/QuarkusLangfuseAsyncClientCreator.java), [`LangfuseApiCreator`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/LangfuseApiCreator.java) and [`LangfuseSpanProcessorCreator`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/LangfuseSpanProcessorCreator.java). Each takes everything it needs from `SyntheticCreationalContext#getInjectedReference`, so there is no bytecode recorder in the extension — see [issue #194](https://github.com/quarkiverse/quarkus-langfuse/issues/194) for why the deprecated `@Recorder`/`RuntimeValue` wiring was dropped
- Jackson mixin wiring via the unpacked `quarkus-ai-telemetry-langfuse-client` models
- [`LangfuseErrorBodies`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/client/jaxrs/LangfuseErrorBodies.java) — error body parsing using Vert.x `JsonObject`, which avoids pulling a JSON mapper into the exception path
- [`LangfuseHttpClientOptionsCustomizer`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/LangfuseHttpClientOptionsCustomizer.java) — configures `HttpClientOptions` for `export-target=ALL`: enables SSL and ALPN for `https://` URLs, applies TLS settings from the Quarkus TLS registry via `TlsConfigUtils.configure(HttpClientOptions, TlsConfiguration)` (which shares the same signature in Quarkus 3.40 and 4.0), and handles proxy configuration (`quarkus.ai-telemetry.langfuse.otel.proxy-options.*` with fallback to JDK system properties)
- [`FailureLoggingSpanExporter`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/FailureLoggingSpanExporter.java) — wraps the raw Vert.x OTLP exporter to intercept failed batch exports (which OTel's `BatchSpanProcessor` only logs at `FINE`), logging a single `WARN` per failed batch with the target URL and root cause / HTTP error response, and the full stack trace at `DEBUG`
- [`FilteringAISpanExporter`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/FilteringAISpanExporter.java) — for `span-filter=AI_ONLY`, drops spans that carry neither a `gen_ai.*` attribute (other than `gen_ai.conversation.id`) nor a `langfuse.observation.*` attribute, keeping ancestor spans so trace structure survives
- [`LangfuseAttributeEnrichingSpanExporter`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/LangfuseAttributeEnrichingSpanExporter.java) — outermost exporter in the chain (so it runs regardless of `span-filter`); adds `langfuse.environment` to every span and maps the GenAI semconv message attributes to `langfuse.trace.input` / `langfuse.trace.output`. The resolution lives in [`GenAiMessageAttributes`](providers/langfuse/runtime/src/main/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/GenAiMessageAttributes.java): `gen_ai.input.messages` (merged with `gen_ai.system_instructions`) → string-valued `gen_ai.input.messages` → deprecated `gen_ai.prompt`, and `gen_ai.output.messages` → string-valued `gen_ai.output.messages` → deprecated `gen_ai.completion`. Structured (`AttributeKey.valueKey`) values are rendered with `Value.asString()` because Langfuse's OTLP ingestion has no `kvlistValue` branch and would otherwise store stringified OTLP envelopes. Input and output are resolved independently

### `providers/langfuse/deployment`

The Quarkus build-time processor ([`providers/langfuse/deployment/src/main/java/io/quarkiverse/aitelemetry/langfuse/deployment/LangfuseProcessor.java`](providers/langfuse/deployment/src/main/java/io/quarkiverse/aitelemetry/langfuse/deployment/LangfuseProcessor.java)), a `@BuildStep` class that:

- Registers synthetic CDI beans for the client and API, each backed by a runtime-module `BeanCreator` and reserved with
  priority `0` so an application-supplied bean of the same type wins
- Registers the [`LangfuseApiBuilderFactory`](providers/langfuse/client/src/main/java/io/quarkiverse/aitelemetry/langfuse/api/spi/LangfuseApiBuilderFactory.java) ServiceLoader provider for native image
- Registers LangChain4j capabilities when `quarkus-langchain4j` is available
- Handles OTel span export configuration (LANGFUSE_ONLY vs. ALL backends)

Quarkus indexes the generated client classes and Jackson mixin as part of the extension runtime JAR.

## Compatibility Matrix

| Extension version         | Quarkus  | Langchain4j | Java |
|---------------------------|----------|-------------|------|
| main (0.10.0, unreleased) | 4.0.1    | 2.0.0       | 21+  |
| 0.9.3 (latest)            | 3.40.1.2 | 1.15.1      | 17+  |

The 0.9.x line is the last to support Quarkus 3 and Java 17; 0.10.0 and every later release target Quarkus 4 only and require Java 21 or later.

There is a single baseline: `quarkus.version` in the parent POM. The `quarkus.baseline.version` / `quarkus4.version` / `quarkus4-langchain4j.version` properties, the `quarkus4` Maven profile and the `build-quarkus4` CI job all existed to build the tree twice and are gone — the ordinary `build` and `native-build` jobs in [`.github/workflows/build.yml`](.github/workflows/build.yml) are now the Quarkus 4 signal. [`.github/quarkus-ecosystem-test`](.github/quarkus-ecosystem-test) still overrides `quarkus.version` directly to build against Quarkus `main` nightly.

Java 21 is the floor because Quarkus 4 requires it; the CI matrix covers 21 and 25.

## Client design history

The client module separates the generated endpoint interfaces from the Quarkus HTTP implementation through a ServiceLoader SPI. The design follows the API and transport split proposed in [langfuse-java PR #36](https://github.com/langfuse/langfuse-java/pull/36).

## Nightly Snapshot Build Status

The [Quarkus ecosystem CI workflow](https://github.com/quarkiverse/quarkus-ai-telemetry/actions/workflows/quarkus-snapshot.yaml) (`quarkus-snapshot.yaml`) runs nightly against Quarkus `main` via the [`quarkiversebot`](https://github.com/apps/quarkusbot). Two causes of long-running failures have been resolved:

1. **The `TlsConfiguration` split.** Quarkus 4 removed `TlsConfiguration.getSSLOptions()` in favour of `getServerSSLOptions()` / `getClientSSLOptions()`, and `LangfuseHttpClientOptionsCustomizerTests` stubbed the Quarkus 3 shape, so the build stopped at compiling `runtime`'s test sources. Production code was never affected. With Quarkus 4 as the only target the test names the Quarkus 4 members directly — see the TLS entry under [Key Design Decisions](#key-design-decisions).

2. **LangChain4j `OpenAiRestApi$ObjectMapperHolder` initialised at build time.** The native image build of `integration-tests/langfuse-api-tests` (now `integration-tests/providers/langfuse/api`) failed because `OpenAiRestApi` is registered for reflection, which on the Quarkus 4 line pulls in all nest members and so initialises the holder at build time, where `Arc.container()` is still null. This needed a `quarkus.native.additional-build-args=--initialize-at-run-time=...` workaround. Fixed upstream in [quarkus-langchain4j#3173](https://github.com/quarkiverse/quarkus-langchain4j/pull/3173) (merged 2026-11-13, released in LangChain4j 2.0.0), so the property is gone — the native build of that module is green without it. [quarkusio/quarkus#58088](https://github.com/quarkusio/quarkus/issues/58088), which asks whether a nest-member reflection *query* registration should imply type reachability at all, is still open but no longer affects this extension.

Note that `quarkus.native.additional-build-args` is a single comma-separated value, so if anything else ever needs a native build arg in that module it must join one line rather than add a second.


## Recent History

| Commit | PR | Description |
|--------|----|-------------|
| | [#127](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/127) | Rename to `quarkus-ai-telemetry` — new groupId `io.quarkiverse.aitelemetry`, `quarkus-ai-telemetry-langfuse*` artifacts under `providers/langfuse`, ITs under `integration-tests/providers/langfuse`, new `quarkus-ai-telemetry-bom`, config prefix `quarkus.ai-telemetry.langfuse.*`, Java packages and capability `io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry.langfuse` (old capability still provided, deprecated) |
| | [#149](https://github.com/quarkiverse/quarkus-langfuse/issues/149) | Move the baseline to Quarkus 4.0.1 / Java 21 / Jackson 3 — deleted the three `runtime-compat-*` modules, the exporter-factory SPI and its build-time detection, the `quarkus4` profile and the `build-quarkus4` CI job |
| | [#165](https://github.com/quarkiverse/quarkus-langfuse/pull/165) | Make the Quarkus ecosystem CI build green again — version-agnostic TLS unit test, Quarkus 4 pins refreshed to 4.0.0.Beta2 / LangChain4j 2.0.0.Beta2, new `quarkus4` profile and `build-quarkus4` PR CI job, native `ObjectMapperHolder` workaround |
| `0bb7e56` | [#152](https://github.com/quarkiverse/quarkus-langfuse/pull/152) | Make the build work against Quarkus 4 (Jackson 3, Vert.x 5) — renamed compat modules, added Jackson 3 mixins, fixed OTel sampler |
| `df7822c` | [#150](https://github.com/quarkiverse/quarkus-langfuse/pull/150) | Support both Quarkus 3 and Quarkus 4 OTel HttpExporter packages via SPI |
| `cf3d666` | [#147](https://github.com/quarkiverse/quarkus-langfuse/pull/147) | Release 0.9.0 |
| `f69e4bb` | [#121](https://github.com/quarkiverse/quarkus-langfuse/pull/121) | Drop split OTel support (Quarkus 3.40 LTS baseline unified the OTel packages) |
| `91e0559` | [#142](https://github.com/quarkiverse/quarkus-langfuse/pull/142) | Refresh generated client against updated Langfuse OpenAPI spec |
| `ed3a716` | [#144](https://github.com/quarkiverse/quarkus-langfuse/pull/144) | Pin default Langfuse images to spec's server release |

## Key Design Decisions

- **API/client decoupling via ServiceLoader** — follows the pattern established in `langfuse-java` PR #36 and the docling-java project: models and API interfaces in the client module, HTTP transport in the runtime module.
- **Jakarta RS at the transport boundary** — Quarkus supplies `quarkus-rest-client-jackson` (Jakarta REST Client) as the default HTTP implementation; the API layer has no HTTP dependency.
- **Optional OTel and LangChain4j** — neither is required; they activate only when on the classpath. The deployment module detects availability and configures accordingly.
- **Generated models, hand-coded operations** — the REST client is auto-generated from OpenAPI, but the higher-level API (`LangfuseOperations`) and the Quarkus integration (Dev Services, OTel exporter, config) are hand-written.
- **Jackson wiring lives in the templates, polymorphism fixes in a Mixin** — the generated models carry Jackson 3 databind annotations emitted by the custom mustache templates (`@JsonDeserialize(builder = …)`, `@JsonPOJOBuilder`, and per-model serializer/deserializer pairs for `oneOf`/`anyOf`). What the generator cannot get right — telling `ChatMessage` from `PlaceholderMessage` when both match — is fixed in `runtime` with a `@JacksonMixin` rather than by hand-editing generated code.
- **OTel Exporter TLS and Proxy via `TlsConfigUtils`** — rather than duplicating OTel exporter internals, `LangfuseSpanProcessor` passes a `Consumer<HttpClientOptions>` customizer straight to the `quarkus-opentelemetry` Vert.x sender. TLS configuration delegates to the shared Quarkus helper `TlsConfigUtils.configure(HttpClientOptions, TlsConfiguration)`, honouring the Quarkus TLS registry (`quarkus.ai-telemetry.langfuse.otel.tls-configuration-name` or default). Failed batch exports are wrapped with `FailureLoggingSpanExporter` to log at WARN with the cause instead of silent FINE.

  Quarkus 4 sources trust options, key/cert options, `trustAll`, hostname verification and ALPN from `TlsConfiguration.getClientSSLOptions()`, replacing Quarkus 3's `getTrustStoreOptions()` / `getKeyStoreOptions()` / `isTrustAll()` / `getSSLOptions()`. While both lines had to build, neither `runtime` production code nor its tests could name any member that existed on only one of them, so [`LangfuseHttpClientOptionsCustomizerTests`](providers/langfuse/runtime/src/test/java/io/quarkiverse/aitelemetry/langfuse/runtime/otel/LangfuseHttpClientOptionsCustomizerTests.java) was narrowed to version-stable behaviour (`usesSni()` → `isForceSni()`, SSL/ALPN, trustAll, registry resolution). That constraint is gone with Quarkus 4 as the only target, and the test may now stub `getClientSSLOptions()` to recover the trust-store coverage directly.

  Either way, that real trust-store options reach the HTTP client is asserted end-to-end by the deployment module's [`BaseHttpsSpanExportTests`](providers/langfuse/deployment/src/test/java/io/quarkiverse/aitelemetry/langfuse/deployment/otel/BaseHttpsSpanExportTests.java) and its subclasses, which run a real TLS handshake against an HTTPS WireMock server. Do not weaken those tests.
