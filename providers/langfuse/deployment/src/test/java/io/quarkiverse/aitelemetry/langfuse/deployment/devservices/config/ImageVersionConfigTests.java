package io.quarkiverse.aitelemetry.langfuse.deployment.devservices.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.testcontainers.config.LangfuseConfig;
import io.quarkus.runtime.configuration.DurationConverter;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.SmallRyeConfigBuilder;

class ImageVersionConfigTests {
    private static LangfuseDevServicesConfig config(Map<String, String> properties) {
        return new SmallRyeConfigBuilder()
                .addDefaultInterceptors()
                .withConverter(Duration.class, 100, new DurationConverter())
                .withMapping(LangfuseDevServicesConfig.class, "quarkus.ai-telemetry.langfuse.devservices")
                .withSources(new PropertiesConfigSource(properties, "test", 100))
                .build()
                .getConfigMapping(LangfuseDevServicesConfig.class, "quarkus.ai-telemetry.langfuse.devservices");
    }

    @Test
    void defaultsToTheVersionTheClientWasGeneratedFrom() {
        var config = config(Map.of());

        assertThat(config.langfuse().imageVersion())
                .isEqualTo(LangfuseConfig.SERVER_VERSION);

        assertThat(config.langfuse().imageName())
                .isEqualTo("docker.io/langfuse/langfuse:" + LangfuseConfig.SERVER_VERSION);

        assertThat(config.worker().imageName())
                .isEqualTo("docker.io/langfuse/langfuse-worker:" + LangfuseConfig.SERVER_VERSION);
    }

    @Test
    void imageVersionMovesTheServerAndTheWorkerTogether() {
        var config = config(Map.of("quarkus.ai-telemetry.langfuse.devservices.langfuse.image-version", "4.55.0"));

        assertThat(config.langfuse().imageName())
                .isEqualTo("docker.io/langfuse/langfuse:4.55.0");

        assertThat(config.worker().imageName())
                .isEqualTo("docker.io/langfuse/langfuse-worker:4.55.0");
    }

    @Test
    void explicitImageNamesTakePrecedenceOverImageVersion() {
        var config = config(Map.of(
                "quarkus.ai-telemetry.langfuse.devservices.langfuse.image-version", "4.55.0",
                "quarkus.ai-telemetry.langfuse.devservices.langfuse.image-name", "registry.example.com/lf/langfuse:custom",
                "quarkus.ai-telemetry.langfuse.devservices.worker.image-name", "registry.example.com/lf/worker:custom"));

        assertThat(config.langfuse().imageName())
                .isEqualTo("registry.example.com/lf/langfuse:custom");

        assertThat(config.worker().imageName())
                .isEqualTo("registry.example.com/lf/worker:custom");
    }
}
