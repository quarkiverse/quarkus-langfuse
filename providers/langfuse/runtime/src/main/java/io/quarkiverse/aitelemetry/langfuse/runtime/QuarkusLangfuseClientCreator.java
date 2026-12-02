package io.quarkiverse.aitelemetry.langfuse.runtime;

import io.quarkiverse.aitelemetry.langfuse.client.LangfuseClientBuilder;
import io.quarkiverse.aitelemetry.langfuse.client.QuarkusLangfuseClient;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.arc.BeanCreator;
import io.quarkus.arc.SyntheticCreationalContext;

/**
 * Creates the synthetic {@link QuarkusLangfuseClient} bean.
 * <p>
 * Public only so that the synthetic bean's generated creator bytecode can instantiate it; this is
 * not part of the extension's API.
 */
public class QuarkusLangfuseClientCreator implements BeanCreator<QuarkusLangfuseClient> {
    @Override
    public QuarkusLangfuseClient create(SyntheticCreationalContext<QuarkusLangfuseClient> context) {
        return new LangfuseClientBuilder<>(context.getInjectedReference(LangfuseConfig.class), QuarkusLangfuseClient.class)
                .build();
    }
}
