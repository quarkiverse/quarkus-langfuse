package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApiException;
import io.quarkiverse.aitelemetry.langfuse.api.model.TraceDeleteMultipleRequest;
import io.quarkiverse.aitelemetry.langfuse.api.observations.ObservationsApi.APIObservationsGetManyRequest;
import io.quarkiverse.aitelemetry.langfuse.api.trace.TraceApi.APITraceDeleteMultipleRequest;
import io.quarkiverse.aitelemetry.langfuse.api.trace.TraceApi.APITraceDeleteRequest;
import io.quarkus.test.junit.QuarkusTest;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class TraceApiAsyncTest {

    private static final String TRACE_ID = UUID.randomUUID().toString().replace("-", "");
    private static final String TRACE_NAME = "async-trace-api-test-" + UUID.randomUUID();

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void ingestTrace() {
        // Ingest via OTel — legacy ingestion rejects trace-create in v4 events_only mode
        assertThat(OtelTestHelper.ingestTraceAsync(client, TRACE_ID, TRACE_NAME))
                .succeedsWithin(Duration.ofSeconds(5));
    }

    @Test
    @Order(2)
    void queryTraceDataViaV2Observations() {
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(1))
                .ignoreExceptionsMatching(LangfuseApiException.class::isInstance)
                .untilAsserted(() -> assertThat(client.asyncObservations().observationsGetMany(
                        APIObservationsGetManyRequest.newBuilder()
                                .traceId(TRACE_ID)
                                .build()))
                        .succeedsWithin(Duration.ofSeconds(5))
                        .satisfies(response -> assertThat(response.getData())
                                .isNotEmpty()
                                .anyMatch(o -> TRACE_NAME.equals(o.getName()))));
    }

    @Test
    @Order(3)
    void traceDelete() {
        assertThat(client.asyncTrace().traceDelete(
                APITraceDeleteRequest.newBuilder()
                        .traceId(TRACE_ID)
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }

    @Test
    @Order(3)
    void traceDeleteMultiple() {
        assertThat(client.asyncTrace().traceDeleteMultiple(
                APITraceDeleteMultipleRequest.newBuilder()
                        .traceDeleteMultipleRequest(TraceDeleteMultipleRequest.builder()
                                .traceIds(List.of(UUID.randomUUID().toString()))
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }
}
