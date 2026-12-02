package io.quarkiverse.aitelemetry.langfuse.runtime;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.arc.SyntheticCreationalContext;

/**
 * The client creators are the first thing to touch {@link LangfuseConfig}, so they are where the
 * missing-configuration failures surface.
 */
class LangfuseClientCreatorTests {
    @Test
    void noBaseUrlSet() {
        var config = mock(LangfuseConfig.class);

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseClientCreator().create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.base-url' cannot be null or empty");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseAsyncClientCreator()
                        .create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.base-url' cannot be null or empty");
    }

    @Test
    void noPublicKeySet() {
        var config = mock(LangfuseConfig.class);
        when(config.baseUrl()).thenReturn("http://localhost:8080");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseClientCreator().create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.public-key' cannot be null or empty");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseAsyncClientCreator()
                        .create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.public-key' cannot be null or empty");
    }

    @Test
    void noSecretKeySet() {
        var config = mock(LangfuseConfig.class);
        when(config.baseUrl()).thenReturn("http://localhost:8080");
        when(config.publicKey()).thenReturn("publicKey");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseClientCreator().create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.secret-key' cannot be null or empty");

        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> new QuarkusLangfuseAsyncClientCreator()
                        .create(contextFor(config)))
                .withMessage("'quarkus.ai-telemetry.langfuse.secret-key' cannot be null or empty");
    }

    @SuppressWarnings("unchecked")
    private static <T> SyntheticCreationalContext<T> contextFor(LangfuseConfig config) {
        var context = (SyntheticCreationalContext<T>) mock(SyntheticCreationalContext.class);
        when(context.getInjectedReference(LangfuseConfig.class)).thenReturn(config);

        return context;
    }
}
