package io.quarkiverse.aitelemetry.migration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.openrewrite.properties.Assertions.properties;
import static org.openrewrite.yaml.Assertions.yaml;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

class ConfigKeysTests implements RewriteTest {
    private static final String RECIPE = "io.quarkiverse.aitelemetry.migration.MigrateConfigKeys";

    @Override
    public void defaults(RecipeSpec spec) {
        // The default of 2 cycles also proves idempotence: the second cycle must change nothing
        spec.recipeFromResources(RECIPE);
    }

    @Test
    void propertiesKeysIncludingProfilesAndNegatives() {
        rewriteRun(properties(
                """
                        quarkus.langfuse.base-url=http://localhost:3000
                        quarkus.langfuse.public-key=pk
                        %dev.quarkus.langfuse.secret-key=sk
                        %test.quarkus.langfuse.devservices.enabled=false
                        quarkus.langfuse.devservices.server.container-env.LANGFUSE_INIT_ORG_ID=my-org
                        quarkus.langfuse-other.key=untouched
                        my.quarkus.langfuse.x=untouched
                        quarkus.langchain4j.openai.api-key=untouched
                        quarkus.http.port=8080
                        """,
                """
                        quarkus.ai-telemetry.langfuse.base-url=http://localhost:3000
                        quarkus.ai-telemetry.langfuse.public-key=pk
                        %dev.quarkus.ai-telemetry.langfuse.secret-key=sk
                        %test.quarkus.ai-telemetry.langfuse.devservices.enabled=false
                        quarkus.ai-telemetry.langfuse.devservices.server.container-env.LANGFUSE_INIT_ORG_ID=my-org
                        quarkus.langfuse-other.key=untouched
                        my.quarkus.langfuse.x=untouched
                        quarkus.langchain4j.openai.api-key=untouched
                        quarkus.http.port=8080
                        """,
                spec -> spec.path("src/main/resources/application.properties")));
    }

    @Test
    void nestedYaml() {
        rewriteRun(yaml(
                """
                        quarkus:
                          http:
                            port: 8080
                          langfuse:
                            base-url: http://localhost:3000
                            public-key: pk
                        "%dev":
                          quarkus:
                            langfuse:
                              secret-key: sk
                        """,
                spec -> spec.path("src/main/resources/application.yaml").after(actual -> {
                    // ChangeQuarkusPropertyKey reformats the file, so assert on content, not on layout
                    assertThat(actual)
                            .contains("ai-telemetry:")
                            .contains("base-url: http://localhost:3000")
                            .contains("secret-key: sk")
                            .doesNotContain("langfuse:\n    base-url");
                    return actual;
                })));
    }

    @Test
    void yamlDottedKeys() {
        rewriteRun(yaml(
                """
                        quarkus.langfuse.base-url: http://localhost:3000
                        "%prod":
                          quarkus.langfuse.public-key: pk
                        """,
                spec -> spec.path("src/test/resources/application.yml").after(actual -> {
                    assertThat(actual)
                            .contains("ai-telemetry")
                            .doesNotContain("quarkus.langfuse.")
                            .doesNotContain("quarkus:\n  langfuse:");
                    return actual;
                })));
    }

    @Test
    void profileFilesInBothYamlSpellings() {
        var before = """
                quarkus:
                  langfuse:
                    base-url: http://x
                """;
        rewriteRun(
                yaml(before, spec -> spec.path("src/main/resources/application-dev.yml").after(this::assertMigrated)),
                yaml(before, spec -> spec.path("src/main/resources/application-prod.yaml").after(this::assertMigrated)));
    }

    @Test
    void microprofileConfigProperties() {
        rewriteRun(properties(
                "quarkus.langfuse.base-url=http://x\n",
                "quarkus.ai-telemetry.langfuse.base-url=http://x\n",
                spec -> spec.path("src/main/resources/META-INF/microprofile-config.properties")));
    }

    @Test
    void otherPropertiesFilesAreUntouched() {
        rewriteRun(properties(
                """
                        quarkus.langfuse.base-url=http://x
                        a=${quarkus.langfuse.host}
                        quarkus.log.category."io.quarkiverse.langfuse".level=DEBUG
                        """,
                spec -> spec.path("src/main/resources/other.properties")));
    }

    @Test
    void valueReferences() {
        rewriteRun(properties(
                """
                        quarkus.langfuse.api.timeout=${quarkus.langfuse.timeout}
                        quarkus.langfuse.environment=${LANGFUSE_ENV:${quarkus.langfuse.base-url}}
                        a=${quarkus.langfuse.host}:${quarkus.langfuse.port}/x
                        b=${quarkus.langfuse.secret-key:${quarkus.langfuse.public-key}}
                        c=${quarkus.langfuse.base-url:http://$x}
                        %dev.d=${quarkus.langfuse.base-url}
                        e=quarkus.langfuse.base-url
                        f=${my.quarkus.langfuse.x}
                        g=${quarkus.langfuse-other.x}
                        """,
                """
                        quarkus.ai-telemetry.langfuse.api.timeout=${quarkus.ai-telemetry.langfuse.timeout}
                        quarkus.ai-telemetry.langfuse.environment=${LANGFUSE_ENV:${quarkus.ai-telemetry.langfuse.base-url}}
                        a=${quarkus.ai-telemetry.langfuse.host}:${quarkus.ai-telemetry.langfuse.port}/x
                        b=${quarkus.ai-telemetry.langfuse.secret-key:${quarkus.ai-telemetry.langfuse.public-key}}
                        c=${quarkus.ai-telemetry.langfuse.base-url:http://$x}
                        %dev.d=${quarkus.ai-telemetry.langfuse.base-url}
                        e=quarkus.langfuse.base-url
                        f=${my.quarkus.langfuse.x}
                        g=${quarkus.langfuse-other.x}
                        """,
                spec -> spec.path("src/main/resources/application.properties")));
    }

    @Test
    void valueReferencesInYaml() {
        rewriteRun(yaml(
                """
                        app:
                          url: "${quarkus.langfuse.base-url}/api"
                          list:
                            - ${quarkus.langfuse.public-key}
                        """,
                """
                        app:
                          url: "${quarkus.ai-telemetry.langfuse.base-url}/api"
                          list:
                            - ${quarkus.ai-telemetry.langfuse.public-key}
                        """,
                spec -> spec.path("src/main/resources/application-dev.yaml")));
    }

    @Test
    void logCategoryKeysInProperties() {
        rewriteRun(properties(
                """
                        quarkus.log.category."io.quarkiverse.langfuse".level=DEBUG
                        quarkus.log.category."io.quarkiverse.langfuse.runtime.otel".level=TRACE
                        quarkus.log.category."io.quarkiverse.langfuse.runtime.jackson".level=TRACE
                        quarkus.log.category."io.quarkiverse.langfuse.runtime.langchain4j".level=TRACE
                        %dev.quarkus.log.category."com.langfuse.api".min-level=TRACE
                        quarkus.log.category."com.langfuse.testcontainers".level=DEBUG
                        quarkus.log.category."io.quarkiverse.langfuse-other".level=INFO
                        quarkus.log.category."org.acme".level=INFO
                        """,
                """
                        quarkus.log.category."io.quarkiverse.aitelemetry.langfuse".level=DEBUG
                        quarkus.log.category."io.quarkiverse.aitelemetry.langfuse.otel".level=TRACE
                        quarkus.log.category."io.quarkiverse.aitelemetry.langfuse.jackson".level=TRACE
                        quarkus.log.category."io.quarkiverse.aitelemetry.langfuse.langchain4j".level=TRACE
                        %dev.quarkus.log.category."io.quarkiverse.aitelemetry.langfuse.api".min-level=TRACE
                        quarkus.log.category."io.quarkiverse.aitelemetry.langfuse.testcontainers".level=DEBUG
                        quarkus.log.category."io.quarkiverse.langfuse-other".level=INFO
                        quarkus.log.category."org.acme".level=INFO
                        """,
                spec -> spec.path("src/main/resources/application.properties")));
    }

    @Test
    void unrelatedKeysAndFilesStayUntouched() {
        rewriteRun(
                properties("quarkus.langchain4j.openai.api-key=x\nquarkus.http.port=8080\n",
                        spec -> spec.path("src/main/resources/application.properties")),
                yaml("quarkus:\n  langchain4j:\n    openai:\n      api-key: x\n",
                        spec -> spec.path("src/main/resources/application.yaml")));
    }

    @Test
    void kubernetesConfigMapKeys() {
        rewriteRun(
                yaml("""
                        apiVersion: v1
                        kind: ConfigMap
                        metadata:
                          name: app-config
                        data:
                          quarkus.langfuse.base-url: http://langfuse-web:3000
                          "quarkus.langfuse.public-key": pk
                          'quarkus.langfuse.secret-key': sk
                          quarkus.http.port: "8080"
                          other: https://quarkus.langfuse.example.com/quarkus.langfuse.x
                        """,
                        """
                                apiVersion: v1
                                kind: ConfigMap
                                metadata:
                                  name: app-config
                                data:
                                  quarkus.ai-telemetry.langfuse.base-url: http://langfuse-web:3000
                                  "quarkus.ai-telemetry.langfuse.public-key": pk
                                  'quarkus.ai-telemetry.langfuse.secret-key': sk
                                  quarkus.http.port: "8080"
                                  other: https://quarkus.langfuse.example.com/quarkus.langfuse.x
                                """.stripIndent(),
                        spec -> spec.path("src/main/kubernetes/dependencies.yml")),
                yaml("data:\n  quarkus.langfuse.base-url: x\n",
                        "data:\n  quarkus.ai-telemetry.langfuse.base-url: x\n",
                        spec -> spec.path("app/src/main/kubernetes/openshift.yaml")));
    }

    @Test
    void kubernetesKeysOutsideTheFolderStayUntouched() {
        // Manifests elsewhere (k8s/, helm/, CI) are manual steps, as for the env vars
        rewriteRun(
                yaml("data:\n  quarkus.langfuse.base-url: x\n", spec -> spec.path("k8s/configmap.yaml")),
                yaml("data:\n  quarkus.langfuse.base-url: x\n", spec -> spec.path(".github/workflows/ci.yml")));
    }

    private String assertMigrated(String actual) {
        assertThat(actual)
                .contains("ai-telemetry")
                .doesNotContain("quarkus:\n  langfuse:");
        return actual;
    }
}
