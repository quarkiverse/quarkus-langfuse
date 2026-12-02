package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.OpentelemetryExportTracesRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelAttribute;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelAttributeValue;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelResource;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelResourceSpan;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelScope;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelScopeSpan;
import io.quarkiverse.aitelemetry.langfuse.api.model.OtelSpan;
import io.quarkiverse.aitelemetry.langfuse.api.opentelemetry.OpentelemetryApi.APIOpentelemetryExportTracesRequest;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class OpentelemetryApiAsyncTest {

    @Inject
    LangfuseApi client;

    @Test
    void exportTraces() {
        var traceId = UUID.randomUUID().toString().replace("-", "");
        var spanId = traceId.substring(0, 16);
        var nowNanos = String.valueOf(System.currentTimeMillis() * 1_000_000L);

        var span = OtelSpan.builder()
                .traceId(traceId)
                .spanId(spanId)
                .name("async-otel-test-span")
                .kind(1)
                .startTimeUnixNano(nowNanos)
                .endTimeUnixNano(String.valueOf(Long.parseLong(nowNanos) + 1_000_000_000L))
                .attributes(List.of(
                        OtelAttribute.builder()
                                .key("test.attribute")
                                .value(OtelAttributeValue.builder()
                                        .stringValue("async-test-value")
                                        .build())
                                .build()))
                .build();

        var resourceSpan = OtelResourceSpan.builder()
                .resource(OtelResource.builder()
                        .attributes(List.of(
                                OtelAttribute.builder()
                                        .key("langfuse.trace.name")
                                        .value(OtelAttributeValue.builder()
                                                .stringValue("async-otel-export-test")
                                                .build())
                                        .build(),
                                OtelAttribute.builder()
                                        .key("service.name")
                                        .value(OtelAttributeValue.builder()
                                                .stringValue("quarkus-langfuse-test")
                                                .build())
                                        .build()))
                        .build())
                .scopeSpans(List.of(OtelScopeSpan.builder()
                        .scope(OtelScope.builder()
                                .name("quarkus-langfuse-test")
                                .version("1.0.0")
                                .build())
                        .spans(List.of(span))
                        .build()))
                .build();

        assertThat(client.asyncOpentelemetry().opentelemetryExportTraces(
                APIOpentelemetryExportTracesRequest.newBuilder()
                        .opentelemetryExportTracesRequest(OpentelemetryExportTracesRequest.builder()
                                .resourceSpans(List.of(resourceSpan))
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5));
    }
}
