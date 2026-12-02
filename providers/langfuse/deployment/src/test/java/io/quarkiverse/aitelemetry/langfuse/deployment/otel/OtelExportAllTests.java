package io.quarkiverse.aitelemetry.langfuse.deployment.otel;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.ConfigProvider;
import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkiverse.aitelemetry.langfuse.runtime.otel.LangfuseOtelConfigSourceFactory;
import io.quarkiverse.aitelemetry.langfuse.runtime.otel.LangfuseSpanProcessor;
import io.quarkus.test.QuarkusExtensionTest;

/**
 * Verifies that when {@code quarkus.ai-telemetry.langfuse.otel.enabled} is set to {@code false},
 * the OTel OTLP exporter is not auto-configured to point at Langfuse, even though
 * the {@code quarkus-opentelemetry} extension is present and Langfuse properties are set.
 */
public class OtelExportAllTests {
    @RegisterExtension
    static final QuarkusExtensionTest extensionTest = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class))
            .overrideConfigKey("quarkus.ai-telemetry.langfuse.devservices.enabled", "false")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.base-url", "http://localhost:3000")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.public-key", "pk-lf-test")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.secret-key", "sk-lf-test");

    @Inject
    Instance<LangfuseSpanProcessor> spanProcessorInstance;

    @Test
    void otelConfigAutoSet() {
        var config = ConfigProvider.getConfig();

        assertThat(config.getValue(LangfuseOtelConfigSourceFactory.OTEL_ENDPOINT_KEY, String.class))
                .as("OTel endpoint should be auto-configured to Langfuse")
                .isIn("http://localhost:4317/", "http://localhost:4318/");
    }

    @Test
    void langfuseSpanProcessor() {
        assertThat(this.spanProcessorInstance.isResolvable())
                .as("LangfuseSpanProcessor should be present")
                .isTrue();
    }
}
