package io.quarkiverse.aitelemetry.langfuse.deployment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response.Status;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.HealthResponse;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.test.QuarkusExtensionTest;

class QuarkusLangfuseApiLogResponsesTests extends RequestResponseLoggingTests {
    @RegisterExtension
    static final QuarkusExtensionTest extensionTest = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class))
            .overrideConfigKey("quarkus.ai-telemetry.langfuse.devservices.enabled", "false")
            .overrideRuntimeConfigKey(LangfuseConfig.BASE_URL_KEY, wiremockUrlForConfig())
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.log-responses", "true")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.public-key", "quarkus")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.secret-key", "quarkus");

    @Inject
    LangfuseApi langfuseApi;

    @Test
    void responseLogged() {
        assertThat(langfuseApi.asyncHealth().healthHealth())
                .succeedsWithin(Duration.ofSeconds(5))
                .isNotNull()
                .extracting(HealthResponse::getStatus)
                .isEqualTo("ok");

        assertThat(LOG_HANDLER.getRecords())
                .singleElement()
                .extracting(
                        LogRecord::getLevel,
                        l -> l.getParameters()[0])
                .containsExactly(
                        Level.INFO,
                        Status.OK.getStatusCode());
    }
}
