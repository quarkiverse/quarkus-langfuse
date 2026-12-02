package io.quarkiverse.aitelemetry.langfuse.deployment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import org.jboss.shrinkwrap.api.ShrinkWrap;
import org.jboss.shrinkwrap.api.spec.JavaArchive;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import io.quarkus.test.QuarkusExtensionTest;

public class NoLangfusePublicKeySetTests {
    @RegisterExtension
    static final QuarkusExtensionTest extensionTest = new QuarkusExtensionTest()
            .setArchiveProducer(() -> ShrinkWrap.create(JavaArchive.class))
            .overrideConfigKey("quarkus.ai-telemetry.langfuse.devservices.enabled", "false")
            .overrideRuntimeConfigKey("quarkus.ai-telemetry.langfuse.base-url", "http://localhost:8080")
            .assertException(t -> assertThat(t)
                    .isNotNull()
                    .hasMessageContaining("Configuration validation failed")
                    .hasMessageContaining(
                            "The config property quarkus.ai-telemetry.langfuse.public-key is required but it could not be found"));

    @Test
    void test() {
        fail("Should not be reached");
    }
}
