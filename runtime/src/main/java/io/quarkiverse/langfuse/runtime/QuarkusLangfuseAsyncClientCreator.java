package io.quarkiverse.langfuse.runtime;

import io.quarkiverse.langfuse.client.LangfuseClientBuilder;
import io.quarkiverse.langfuse.client.QuarkusLangfuseAsyncClient;
import io.quarkiverse.langfuse.config.LangfuseConfig;
import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;

/**
 * Creates the synthetic {@link QuarkusLangfuseAsyncClient} bean.
 * <p>
 * Public only so that the synthetic bean's generated creator bytecode can instantiate it; this is
 * not part of the extension's API.
 */
public class QuarkusLangfuseAsyncClientCreator implements BeanCreator<QuarkusLangfuseAsyncClient> {
    @Override
    public QuarkusLangfuseAsyncClient create(SyntheticCreationalContext<QuarkusLangfuseAsyncClient> context) {
        return new LangfuseClientBuilder<>(context.getInjectedReference(LangfuseConfig.class),
                QuarkusLangfuseAsyncClient.class)
                .build();
    }
}
