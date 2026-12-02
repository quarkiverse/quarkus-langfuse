package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.feedback.FeedbackApi.APIFeedbackSubmitRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.FeedbackTargetType;
import io.quarkiverse.aitelemetry.langfuse.api.model.SubmitFeedbackRequest;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class FeedbackApiAsyncTest {

    @Inject
    LangfuseApi client;

    @Test
    void submitFeedback() {
        assertThat(client.asyncFeedback().feedbackSubmit(
                APIFeedbackSubmitRequest.newBuilder()
                        .submitFeedbackRequest(SubmitFeedbackRequest.builder()
                                .targetType(FeedbackTargetType.PUBLIC_API)
                                .target("scores-create")
                                .feedback("Async integration test feedback")
                                .build())
                        .build()))
                .failsWithin(Duration.ofSeconds(5));
    }
}
