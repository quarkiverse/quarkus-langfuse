package io.quarkiverse.aitelemetry.migration;

import static org.openrewrite.test.SourceSpecs.text;
import static org.openrewrite.yaml.Assertions.yaml;

import org.junit.jupiter.api.Test;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;

class EnvVarsTests implements RewriteTest {
    private static final String ENV_BEFORE = """
            QUARKUS_LANGFUSE_BASE_URL=http://localhost:3000
            QUARKUS_LANGFUSE_PUBLIC_KEY=pk
            QUARKUS_HTTP_PORT=8080
            """;

    private static final String ENV_AFTER = """
            QUARKUS_AI_TELEMETRY_LANGFUSE_BASE_URL=http://localhost:3000
            QUARKUS_AI_TELEMETRY_LANGFUSE_PUBLIC_KEY=pk
            QUARKUS_HTTP_PORT=8080
            """;

    private static final String COMPOSE_BEFORE = """
            services:
              app:
                environment:
                  QUARKUS_LANGFUSE_BASE_URL: http://langfuse:3000
                  QUARKUS_LANGFUSE_SECRET_KEY: ${SECRET}
                  QUARKUS_HTTP_PORT: 8080
            """;

    private static final String COMPOSE_AFTER = """
            services:
              app:
                environment:
                  QUARKUS_AI_TELEMETRY_LANGFUSE_BASE_URL: http://langfuse:3000
                  QUARKUS_AI_TELEMETRY_LANGFUSE_SECRET_KEY: ${SECRET}
                  QUARKUS_HTTP_PORT: 8080
            """;

    private static final String K8S_BEFORE = """
            apiVersion: apps/v1
            kind: Deployment
            spec:
              template:
                spec:
                  containers:
                    - env:
                        - name: QUARKUS_LANGFUSE_BASE_URL
                          value: http://langfuse:3000
            """;

    private static final String K8S_AFTER = K8S_BEFORE.replace("QUARKUS_LANGFUSE_", "QUARKUS_AI_TELEMETRY_LANGFUSE_");

    private static final String DOCKERFILE_BEFORE = "ENV QUARKUS_LANGFUSE_BASE_URL=http://langfuse:3000\n";

    private static final String DOCKERFILE_AFTER = "ENV QUARKUS_AI_TELEMETRY_LANGFUSE_BASE_URL=http://langfuse:3000\n";

    @Override
    public void defaults(RecipeSpec spec) {
        // The default of 2 cycles also proves idempotence: the second cycle must change nothing
        spec.recipeFromResources("io.quarkiverse.aitelemetry.migration.MigrateEnvVars");
    }

    @Test
    void envFiles() {
        rewriteRun(
                text(ENV_BEFORE, ENV_AFTER, spec -> spec.path(".env")),
                text(ENV_BEFORE, ENV_AFTER, spec -> spec.path("deploy/prod.env")),
                text(ENV_BEFORE, ENV_AFTER, spec -> spec.path("services/app/.env")));
    }

    @Test
    void composeFilesInBothYamlSpellings() {
        rewriteRun(
                yaml(COMPOSE_BEFORE, COMPOSE_AFTER, spec -> spec.path("docker-compose.yml")),
                yaml(COMPOSE_BEFORE, COMPOSE_AFTER, spec -> spec.path("docker-compose.dev.yaml")),
                yaml(COMPOSE_BEFORE, COMPOSE_AFTER, spec -> spec.path("compose.yaml")),
                yaml(COMPOSE_BEFORE, COMPOSE_AFTER, spec -> spec.path("compose-override.yml")));
    }

    @Test
    void kubernetesFolder() {
        rewriteRun(
                yaml(K8S_BEFORE, K8S_AFTER, spec -> spec.path("src/main/kubernetes/kubernetes.yml")),
                yaml(K8S_BEFORE, K8S_AFTER, spec -> spec.path("src/main/kubernetes/openshift.yaml")),
                yaml(K8S_BEFORE, K8S_AFTER, spec -> spec.path("app/src/main/kubernetes/kubernetes.yml")));
    }

    @Test
    void dockerFolder() {
        rewriteRun(
                text(DOCKERFILE_BEFORE, DOCKERFILE_AFTER, spec -> spec.path("src/main/docker/Dockerfile.jvm")),
                text(DOCKERFILE_BEFORE, DOCKERFILE_AFTER, spec -> spec.path("app/src/main/docker/Dockerfile.native")));
    }

    @Test
    void filesOutsideThePatternsStayUntouched() {
        // Documented as manual steps: automatic edits to CI files and other manifests are too risky
        rewriteRun(
                yaml(K8S_BEFORE, spec -> spec.path(".github/workflows/ci.yml")),
                yaml(K8S_BEFORE, spec -> spec.path("k8s/deployment.yaml")),
                text("export QUARKUS_LANGFUSE_BASE_URL=x\n", spec -> spec.path("README.md")),
                text(DOCKERFILE_BEFORE, spec -> spec.path("Dockerfile")));
    }

    @Test
    void unrelatedVariablesStayUntouched() {
        rewriteRun(
                text("QUARKUS_HTTP_PORT=8080\nLANGFUSE_URL=x\n", spec -> spec.path(".env")));
    }
}
