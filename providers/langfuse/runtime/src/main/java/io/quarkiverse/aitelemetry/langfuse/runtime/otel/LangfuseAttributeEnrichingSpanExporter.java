package io.quarkiverse.aitelemetry.langfuse.runtime.otel;

import java.util.Collection;

import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.sdk.common.CompletableResultCode;
import io.opentelemetry.sdk.trace.data.DelegatingSpanData;
import io.opentelemetry.sdk.trace.data.SpanData;
import io.opentelemetry.sdk.trace.export.SpanExporter;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.logging.Log;

/**
 * A wrapping {@link SpanExporter} that enriches spans with Langfuse-specific attributes
 * before delegating to the next exporter in the chain.
 * <p>
 * For every span, this exporter adds:
 * <ul>
 * <li>{@code langfuse.environment} — the configured environment name</li>
 * </ul>
 * For spans that carry the message attributes of the GenAI semantic conventions, it additionally adds:
 * <ul>
 * <li>{@code langfuse.trace.input} — from {@code gen_ai.input.messages} merged with
 * {@code gen_ai.system_instructions}, falling back to the deprecated {@code gen_ai.prompt}</li>
 * <li>{@code langfuse.trace.output} — from {@code gen_ai.output.messages}, falling back to the deprecated
 * {@code gen_ai.completion}</li>
 * </ul>
 * Input and output are resolved independently, so a span that carries only one of them still gets it copied.
 * See {@link GenAiMessageAttributes} for the full resolution order.
 * <p>
 * This exporter is placed before both {@link FilteringAISpanExporter} and the raw OTLP exporter,
 * so it works regardless of the configured {@code spanFilter} mode.
 */
final class LangfuseAttributeEnrichingSpanExporter extends DelegatingSpanExporter {
    static final AttributeKey<String> LANGFUSE_ENVIRONMENT = AttributeKey.stringKey("langfuse.environment");
    static final AttributeKey<String> LANGFUSE_TRACE_INPUT = AttributeKey.stringKey("langfuse.trace.input");
    static final AttributeKey<String> LANGFUSE_TRACE_OUTPUT = AttributeKey.stringKey("langfuse.trace.output");

    private final LangfuseConfig config;

    LangfuseAttributeEnrichingSpanExporter(SpanExporter delegate, LangfuseConfig config) {
        super(delegate);
        this.config = config;
    }

    @Override
    public CompletableResultCode export(Collection<SpanData> spans) {
        Log.debug("Enriching exported spans to Langfuse");
        var enriched = spans.stream()
                .map(this::enrich)
                .toList();

        return super.export(enriched);
    }

    private SpanData enrich(SpanData span) {
        Log.debugf("Enriching span %s", span);
        var builder = span.getAttributes()
                .toBuilder()
                .put(LANGFUSE_ENVIRONMENT, this.config.environment());

        GenAiMessageAttributes.resolveInput(span.getAttributes())
                .ifPresent(input -> {
                    Log.debugf("Resolved input '%s' on span '%s'. Copying value to '%s' attribute", input, span.getName(),
                            LANGFUSE_TRACE_INPUT);
                    builder.put(LANGFUSE_TRACE_INPUT, input);
                });

        GenAiMessageAttributes.resolveOutput(span.getAttributes())
                .ifPresent(output -> {
                    Log.debugf("Resolved output '%s' on span '%s'. Copying value to '%s' attribute", output, span.getName(),
                            LANGFUSE_TRACE_OUTPUT);
                    builder.put(LANGFUSE_TRACE_OUTPUT, output);
                });

        var enrichedAttributes = builder.build();

        return new DelegatingSpanData(span) {
            @Override
            public Attributes getAttributes() {
                return enrichedAttributes;
            }

            @Override
            public int getTotalAttributeCount() {
                return enrichedAttributes.size();
            }
        };
    }
}
