package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApiException;
import io.quarkiverse.aitelemetry.langfuse.api.model.ObservationV2;
import io.quarkiverse.aitelemetry.langfuse.api.observations.ObservationsApi.APIObservationsGetManyRequest;
import io.quarkus.test.junit.QuarkusTest;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class ObservationsApiTest {

    private static final String TRACE_ID = UUID.randomUUID().toString().replace("-", "");
    private static final String SPAN_NAME = "observations-test-span-" + UUID.randomUUID();

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void ingestTraceWithSpan() {
        // Ingest via OTel — legacy ingestion rejects trace-create in v4 events_only mode
        OtelTestHelper.ingestTraceWithSpan(client, TRACE_ID, "observations-test-trace", SPAN_NAME);
    }

    @Test
    @Order(2)
    void listObservationsViaV2Api() {
        // Poll until the OTel-ingested span appears — ingestion is eventually consistent
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(1))
                .ignoreExceptionsMatching(LangfuseApiException.class::isInstance)
                .untilAsserted(() -> assertThat(client.observations().observationsGetMany(
                        APIObservationsGetManyRequest.newBuilder()
                                .traceId(TRACE_ID)
                                .build()))
                        .satisfies(observations -> {
                            assertThat(observations.getData())
                                    .isNotEmpty()
                                    .anyMatch(o -> SPAN_NAME.equals(o.getName()));

                            var span = observations.getData().stream()
                                    .filter(o -> SPAN_NAME.equals(o.getName()))
                                    .findFirst()
                                    .orElseThrow();

                            assertThat(span)
                                    .satisfies(s -> assertThat(s.getStartTime()).isNotNull())
                                    .extracting(ObservationV2::getTraceId, ObservationV2::getType)
                                    .containsExactly(TRACE_ID, "SPAN");
                        }));
    }
}
