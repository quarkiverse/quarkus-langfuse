package io.quarkiverse.langfuse.client;

import io.quarkiverse.langfuse.QuarkusLangfuseApi;
import io.quarkiverse.langfuse.QuarkusLangfuseApi.QuarkusLangfuseApiBuilder;
import io.quarkiverse.langfuse.api.spi.LangfuseApiBuilderFactory;

public class QuarkusLangfuseApiBuilderFactory implements LangfuseApiBuilderFactory {
    @Override
    public QuarkusLangfuseApiBuilder getBuilder() {
        return QuarkusLangfuseApi.builder();
    }
}
