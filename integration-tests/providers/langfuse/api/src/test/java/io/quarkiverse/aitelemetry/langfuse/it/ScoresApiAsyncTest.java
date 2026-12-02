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

import io.quarkiverse.aitelemetry.langfuse.api.AsyncLangfuseOperations;
import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApiException;
import io.quarkiverse.aitelemetry.langfuse.api.ScoreFilter;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoreRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoreSource;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoreValue;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoresResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScoreDataType;
import io.quarkiverse.aitelemetry.langfuse.api.scores.ScoresApi.APIScoresCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.test.junit.QuarkusTest;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class ScoresApiAsyncTest {

    private static final String TRACE_ID = UUID.randomUUID().toString().replace("-", "");
    private static final String SCORE_NAME = "async-test-score";

    @Inject
    LangfuseApi client;

    @Inject
    AsyncLangfuseOperations asyncLangfuse;

    @Inject
    LangfuseConfig config;

    @Test
    @Order(1)
    void ingestTrace() {
        // Ingest via OTel — legacy ingestion rejects trace-create in v4 events_only mode
        assertThat(OtelTestHelper.ingestTraceAsync(client, TRACE_ID, "async-score-test-trace"))
                .succeedsWithin(Duration.ofSeconds(5));
    }

    @Test
    @Order(1)
    void createScore() {
        assertThat(client.asyncScores().scoresCreate(
                APIScoresCreateRequest.newBuilder()
                        .createScoreRequest(List.of(CreateScoreRequest.builder()
                                .traceId(TRACE_ID)
                                .name(SCORE_NAME)
                                .value(new CreateScoreValue(0.85))
                                .dataType(ScoreDataType.NUMERIC)
                                .source(CreateScoreSource.API)
                                .environment(config.environment())
                                .build()))
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .isInstanceOfSatisfying(CreateScoresResponse.class,
                        response -> assertThat(response.getActualInstance()).isNotNull());
    }

    @Test
    @Order(2)
    void listScoresForTrace() {
        // Query via the scores collection API — the v3 list is now exposed through it.
        await().atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(1))
                .ignoreExceptionsMatching(e -> e instanceof LangfuseApiException)
                .untilAsserted(() -> assertThat(asyncLangfuse.scores().matching(ScoreFilter.builder()
                        .name(SCORE_NAME)
                        .traceId(TRACE_ID)
                        .build()).findAll().subscribeAsCompletionStage())
                        .succeedsWithin(Duration.ofSeconds(5))
                        .satisfies(scores -> assertThat(scores).isNotEmpty()));
    }
}
