package io.quarkiverse.aitelemetry.langfuse.deployment.otel;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

/**
 * Verifies that when {@code quarkus.ai-telemetry.langfuse.otel.enabled} is set to {@code false},
 * the OTel OTLP exporter is not auto-configured to point at Langfuse, even though
 * the {@code quarkus-opentelemetry} extension is present and Langfuse properties are set.
 */
class LangfuseOtelDisabledTests extends BaseOtelDisabledTests {
    @RegisterExtension
    static final QuarkusExtensionTest extensionTest = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class))
            .overrideConfigKey("quarkus.ai-telemetry.langfuse.devservices.enabled", "false")
            .overrideConfigKey("quarkus.ai-telemetry.langfuse.otel.enabled", "false")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.base-url", "http://localhost:3000")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.public-key", "pk-lf-test")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.secret-key", "sk-lf-test");
}
