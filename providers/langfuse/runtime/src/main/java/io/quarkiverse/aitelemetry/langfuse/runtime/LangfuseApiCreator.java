package io.quarkiverse.aitelemetry.langfuse.runtime;

import io.quarkiverse.aitelemetry.langfuse.QuarkusLangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.client.QuarkusLangfuseAsyncClient;
import io.quarkiverse.aitelemetry.langfuse.client.QuarkusLangfuseClient;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;

/**
 * Creates the synthetic {@link LangfuseApi} bean.
 * <p>
 * The clients are resolved as CDI references rather than being constructed here, so that an
 * application that supplies its own {@link QuarkusLangfuseClient} or
 * {@link QuarkusLangfuseAsyncClient} bean overrides the ones this extension registers.
 * <p>
 * Public only so that the synthetic bean's generated creator bytecode can instantiate it; this is
 * not part of the extension's API.
 */
public class LangfuseApiCreator implements BeanCreator<LangfuseApi> {
    @Override
    public LangfuseApi create(SyntheticCreationalContext<LangfuseApi> context) {
        return QuarkusLangfuseApi.builder()
                .client(context.getInjectedReference(QuarkusLangfuseClient.class))
                .asyncClient(context.getInjectedReference(QuarkusLangfuseAsyncClient.class))
                .config(context.getInjectedReference(LangfuseConfig.class))
                .build();
    }
}
