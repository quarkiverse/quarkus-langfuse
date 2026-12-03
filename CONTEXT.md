# Quarkus AI Telemetry — Project Context

## Purpose

`quarkus-ai-telemetry` hosts Quarkus extensions for AI observability, tracing and evaluation. Each observability platform is a *provider*: one extension, one configuration prefix and one documentation section per platform. The project is the umbrella for all of them; the parent issue for generalizing it from a Langfuse-only extension is [#123](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/123).

## Providers

| Provider  | Status    | Context                                                  | README                                         | Documentation                                         |
|-----------|-----------|----------------------------------------------------------|------------------------------------------------|-------------------------------------------------------|
| Langfuse  | Available | [`providers/langfuse/CONTEXT.md`](providers/langfuse/CONTEXT.md) | [`providers/langfuse/README.md`](providers/langfuse/README.md) | [`docs/modules/ROOT/pages/langfuse`](docs/modules/ROOT/pages/langfuse/index.adoc) |
| LangSmith | Planned   | —                                                        | —                                              | —                                                     |
| Arize     | Planned   | —                                                        | —                                              | —                                                     |

## Naming

The project was renamed from `quarkus-langfuse` to `quarkus-ai-telemetry` in [#127](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/127): the repository, groupId (`io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry`), artifact names (`quarkus-langfuse*` → `quarkus-ai-telemetry-langfuse*`), config prefix (`quarkus.langfuse.*` → `quarkus.ai-telemetry.langfuse.*`), Java packages (`io.quarkiverse.langfuse.*` → `io.quarkiverse.aitelemetry.langfuse.*`) and capability (`io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry.langfuse`; the old capability is still provided, deprecated) all changed. Class names and feature names did not. Releases up to 0.10.0 were published under the old coordinates.

## Module Layout

```
quarkus-ai-telemetry-parent/
├── bom                              # quarkus-ai-telemetry-bom (parentless; manages the runtime and deployment artifacts)
├── providers/                       # quarkus-ai-telemetry-providers-parent
│   └── <provider>/                  # quarkus-ai-telemetry-<provider>-parent (today: langfuse)
├── migration                        # quarkus-ai-telemetry-migration (OpenRewrite recipe for users of quarkus-langfuse)
├── integration-tests/               # quarkus-ai-telemetry-integration-tests
│   └── providers/                   # quarkus-ai-telemetry-integration-tests-providers
│       └── <provider>/              # quarkus-ai-telemetry-integration-tests-<provider> (shared IT config)
└── docs                             # Antora reference docs, one module per provider (docs profile only)
```

Every Maven module has a `README.md` that says what the module is and why it exists; each child README links to its parent. Provider-specific modules (for Langfuse: `client`, `testcontainers`, `runtime`, `deployment`) are described in the provider's own [CONTEXT.md](providers/langfuse/CONTEXT.md).

## Baseline

There is a single baseline for the whole tree: `quarkus.version` in the parent POM (Quarkus 4, which requires Java 21; the CI matrix covers 21 and 25). [`.github/quarkus-ecosystem-test`](.github/quarkus-ecosystem-test) overrides it to build against Quarkus `main` in the nightly [Quarkus ecosystem CI workflow](https://github.com/quarkiverse/quarkus-ai-telemetry/actions/workflows/quarkus-snapshot.yaml). Provider-specific compatibility (for example, the Langfuse server version) is in the provider's CONTEXT.md.

## Conventions

- **One extension per provider** — `quarkus-ai-telemetry-<provider>` (runtime) and `quarkus-ai-telemetry-<provider>-deployment`, under the shared groupId `io.quarkiverse.aitelemetry`.
- **Configuration prefix** — `quarkus.ai-telemetry.<provider>.*`.
- **Packages and capability** — `io.quarkiverse.aitelemetry.<provider>`.
- **BOM** — `quarkus-ai-telemetry-bom` manages only published artifacts; modules that are embedded in the runtime or deployment JAR set `maven.deploy.skip` and stay out of it.
- **Integration tests** — `integration-tests/providers/<provider>/`, one module per classpath combination that needs its own test.
- **Optional OTel and LangChain4j** — neither is required; they activate only when on the classpath.
- **Documentation** — each provider owns its README, CONTEXT.md and a folder of Antora pages (`pages/<provider>/`) plus a nav fragment, so adding a provider only adds files. The site navigation is generated from the fragments.

## Adding a Provider

The canonical checklist is the Antora page [Adding a Provider](docs/modules/ROOT/pages/adding-a-provider.adoc). In short: the `providers/<name>` module tree, the BOM entry, `quarkus-extension.yaml`, the `integration-tests/providers/<name>` folder, a README for every module, a provider README and CONTEXT.md, Antora pages under `docs/modules/ROOT/pages/<name>/` with a nav fragment in `docs/modules/ROOT/partials/nav/<name>.adoc` (then regenerate and commit `nav.adoc`), the provider tables (overview, root README, this file) and the CI workflows. Keep that page as the single source of truth and link to it rather than copying it.

## Recent History

| Commit | PR | Description |
|--------|----|-------------|
| | [#124](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/124) | Restructure the documentation around providers — a single Antora module with `pages/<provider>/` folders and a generated, alphabetical `Providers` navigation (`docs/modules/ROOT/pages/langfuse`) with a provider-neutral overview, umbrella `README.md` and `CONTEXT.md`, Langfuse content moved to `providers/langfuse`, a README for every Maven module |
| | [#127](https://github.com/quarkiverse/quarkus-ai-telemetry/issues/127) | Rename to `quarkus-ai-telemetry` — new groupId `io.quarkiverse.aitelemetry`, `quarkus-ai-telemetry-langfuse*` artifacts under `providers/langfuse`, ITs under `integration-tests/providers/langfuse`, new `quarkus-ai-telemetry-bom`, config prefix `quarkus.ai-telemetry.langfuse.*`, Java packages and capability `io.quarkiverse.langfuse` → `io.quarkiverse.aitelemetry.langfuse` (old capability still provided, deprecated) |
| | [#149](https://github.com/quarkiverse/quarkus-langfuse/issues/149) | Move the baseline to Quarkus 4.0.1 / Java 21 / Jackson 3 — deleted the three `runtime-compat-*` modules, the exporter-factory SPI and its build-time detection, the `quarkus4` profile and the `build-quarkus4` CI job |
| | [#165](https://github.com/quarkiverse/quarkus-langfuse/pull/165) | Make the Quarkus ecosystem CI build green again — version-agnostic TLS unit test, Quarkus 4 pins refreshed to 4.0.0.Beta2 / LangChain4j 2.0.0.Beta2, new `quarkus4` profile and `build-quarkus4` PR CI job, native `ObjectMapperHolder` workaround |
| `0bb7e56` | [#152](https://github.com/quarkiverse/quarkus-langfuse/pull/152) | Make the build work against Quarkus 4 (Jackson 3, Vert.x 5) — renamed compat modules, added Jackson 3 mixins, fixed OTel sampler |
| `df7822c` | [#150](https://github.com/quarkiverse/quarkus-langfuse/pull/150) | Support both Quarkus 3 and Quarkus 4 OTel HttpExporter packages via SPI |
| `cf3d666` | [#147](https://github.com/quarkiverse/quarkus-langfuse/pull/147) | Release 0.9.0 |
| `f69e4bb` | [#121](https://github.com/quarkiverse/quarkus-langfuse/pull/121) | Drop split OTel support (Quarkus 3.40 LTS baseline unified the OTel packages) |
| `91e0559` | [#142](https://github.com/quarkiverse/quarkus-langfuse/pull/142) | Refresh generated client against updated Langfuse OpenAPI spec |
| `ed3a716` | [#144](https://github.com/quarkiverse/quarkus-langfuse/pull/144) | Pin default Langfuse images to spec's server release |
