# Documentation

`quarkus-ai-telemetry-docs` builds the Antora reference documentation published at <https://docs.quarkiverse.io/quarkus-ai-telemetry/dev/index.html>.

Part of [Quarkus AI Telemetry](../README.md).

## Layout

The site is one Antora component (`antora.yml`) with a single `ROOT` module:

| Path (under `modules/ROOT`) | Content |
|-----------------------------|---------|
| [`pages/index.adoc`](modules/ROOT/pages/index.adoc) | Provider-neutral overview |
| [`pages/adding-a-provider.adoc`](modules/ROOT/pages/adding-a-provider.adoc) | The conventions for adding a provider |
| [`pages/all-config.adoc`](modules/ROOT/pages/all-config.adoc) | The configuration reference of every provider |
| [`pages/langfuse/`](modules/ROOT/pages/langfuse/index.adoc) | The Langfuse provider: guide, higher-level API operations and configuration reference |
| `partials/nav/<provider>.adoc` | The provider's navigation fragment |
| `nav.adoc` | The site navigation, generated; never edit it by hand |

Only `docs/modules/**` is published; this README is not part of the site.

## Why it exists

Documentation has its own module because the configuration reference is generated from the extensions' config annotations, so the build must run after the runtime and deployment artifacts. Each provider owns a `pages/<provider>/` folder and a navigation fragment, so adding a provider only adds files.

## How it builds

The build (`jbang-maven-plugin`, `quarkus-config-doc-maven-plugin`, `maven-resources-plugin`, `quarkus-antora`) does four things:

- generates `modules/ROOT/nav.adoc` with `scripts/GenerateNav.java`: the `templates/nav.adoc` template, with the `{providers}` line replaced by the `partials/nav/*.adoc` fragments sorted alphabetically under `Providers`
- generates the configuration reference of each provider, and the aggregate of all of them, into `modules/ROOT/pages/includes/`
- copies `templates/includes/attributes.adoc` (with the project version filled in) into `modules/ROOT/pages/includes/`
- copies the images into `_images`, keeping their folders (each provider keeps its images in `assets/images/<provider>/`)

`nav.adoc` and the files in `pages/includes/` are generated and tracked, because https://docs.quarkiverse.io builds the site from the committed `docs/` folder and does not run Maven. Never edit them by hand: run the build and commit the result. CI fails when they are out of date.

## Build

This module is part of the `docs` profile, which is active unless `performRelease` is `true`.

```shell
./mvnw -pl docs -am install -DskipTests
```
