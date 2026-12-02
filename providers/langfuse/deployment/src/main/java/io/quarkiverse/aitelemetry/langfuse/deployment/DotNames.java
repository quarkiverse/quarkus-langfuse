package io.quarkiverse.aitelemetry.langfuse.deployment;

import org.jboss.jandex.DotName;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.client.QuarkusLangfuseAsyncClient;
import io.quarkiverse.aitelemetry.langfuse.client.QuarkusLangfuseClient;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;

public final class DotNames {
    public static final DotName QUARKUS_LANGFUSE_CLIENT = DotName.createSimple(QuarkusLangfuseClient.class);
    public static final DotName QUARKUS_LANGFUSE_ASYNC_CLIENT = DotName.createSimple(QuarkusLangfuseAsyncClient.class);
    public static final DotName LANGFUSE_API = DotName.createSimple(LangfuseApi.class);
    public static final DotName LANGFUSE_CONFIG = DotName.createSimple(LangfuseConfig.class);
    public static final DotName LANGFUSE_SPAN_PROCESSOR = DotName
            .createSimple("io.quarkiverse.aitelemetry.langfuse.runtime.otel.LangfuseSpanProcessor");
    public static final DotName SPAN_PROCESSOR = DotName.createSimple("io.opentelemetry.sdk.trace.SpanProcessor");
    public static final DotName OTEL_RUNTIME_CONFIG = DotName
            .createSimple("io.quarkus.opentelemetry.runtime.config.runtime.OTelRuntimeConfig");
    public static final DotName TLS_CONFIGURATION_REGISTRY = DotName.createSimple("io.quarkus.tls.TlsConfigurationRegistry");
    public static final DotName VERTX = DotName.createSimple("io.vertx.core.Vertx");
    public static final DotName REGISTER_AI_SERVICE = DotName.createSimple("io.quarkiverse.langchain4j.RegisterAiService");

    private DotNames() {
    }
}
