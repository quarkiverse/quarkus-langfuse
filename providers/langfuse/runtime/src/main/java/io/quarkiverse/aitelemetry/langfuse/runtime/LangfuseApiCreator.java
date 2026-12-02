package io.quarkiverse.langfuse.runtime;

import io.quarkiverse.langfuse.QuarkusLangfuseApi;
import io.quarkiverse.langfuse.api.LangfuseApi;
import io.quarkiverse.langfuse.client.QuarkusLangfuseAsyncClient;
import io.quarkiverse.langfuse.client.QuarkusLangfuseClient;
import io.quarkiverse.langfuse.config.LangfuseConfig;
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
