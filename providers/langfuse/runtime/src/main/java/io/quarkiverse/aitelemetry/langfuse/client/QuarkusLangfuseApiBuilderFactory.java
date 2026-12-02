package io.quarkiverse.aitelemetry.langfuse.client;

import io.quarkiverse.aitelemetry.langfuse.QuarkusLangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.QuarkusLangfuseApi.QuarkusLangfuseApiBuilder;
import io.quarkiverse.aitelemetry.langfuse.api.spi.LangfuseApiBuilderFactory;

public class QuarkusLangfuseApiBuilderFactory implements LangfuseApiBuilderFactory {
    @Override
    public QuarkusLangfuseApiBuilder getBuilder() {
        return QuarkusLangfuseApi.builder();
    }
}
