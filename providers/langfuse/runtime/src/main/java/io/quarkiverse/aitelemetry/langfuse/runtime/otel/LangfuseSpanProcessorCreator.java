package io.quarkiverse.aitelemetry.langfuse.runtime.otel;

import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;
import io.quarkus.opentelemetry.runtime.config.runtime.OTelRuntimeConfig;
import io.quarkus.tls.TlsConfigurationRegistry;
import io.vertx.core.Vertx;

/**
 * Creates the synthetic {@link LangfuseSpanProcessor} bean for {@code export-target=ALL}.
 * <p>
 * The bean is always registered when the Langfuse OTel integration is enabled at build time, but it
 * degrades to {@link LangfuseSpanProcessor#noop()} when the OpenTelemetry SDK is turned off at run
 * time through {@code quarkus.otel.sdk.disabled}.
 * <p>
 * Public only so that the synthetic bean's generated creator bytecode can instantiate it; this is
 * not part of the extension's API.
 */
public class LangfuseSpanProcessorCreator implements BeanCreator<LangfuseSpanProcessor> {
    @Override
    public LangfuseSpanProcessor create(SyntheticCreationalContext<LangfuseSpanProcessor> context) {
        return context.getInjectedReference(OTelRuntimeConfig.class).sdkDisabled()
                ? LangfuseSpanProcessor.noop()
                : new LangfuseSpanProcessor(
                        context.getInjectedReference(LangfuseConfig.class),
                        context.getInjectedReference(Vertx.class),
                        context.getInjectedReference(TlsConfigurationRegistry.class));
    }
}
