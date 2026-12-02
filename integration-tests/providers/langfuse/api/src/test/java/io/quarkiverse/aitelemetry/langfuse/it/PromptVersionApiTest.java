package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreatePromptRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateTextPromptRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateTextPromptType;
import io.quarkiverse.aitelemetry.langfuse.api.model.PromptVersionUpdateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.promptVersion.PromptVersionApi;
import io.quarkiverse.aitelemetry.langfuse.api.prompts.PromptsApi;
import io.quarkus.test.junit.QuarkusTest;

/**
 * Integration tests for the Prompt Version API.
 *
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class PromptVersionApiTest {

    private static final String PROMPT_NAME = "test-prompt-version-" + UUID.randomUUID();

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void createPrompt() {
        assertThat(client.prompts().promptsCreate(
                PromptsApi.APIPromptsCreateRequest.newBuilder()
                        .createPromptRequest(new CreatePromptRequest(
                                CreateTextPromptRequest.builder()
                                        .name(PROMPT_NAME)
                                        .prompt("Version 1: Hello {{name}}")
                                        .type(CreateTextPromptType.TEXT)
                                        .labels(List.of("staging"))
                                        .build()))
                        .build()))
                .isNotNull();
    }

    @Test
    @Order(2)
    void updatePromptVersion() {
        assertThat(client.promptVersion().promptVersionUpdate(
                PromptVersionApi.APIPromptVersionUpdateRequest.newBuilder()
                        .name(PROMPT_NAME)
                        .version(1)
                        .promptVersionUpdateRequest(PromptVersionUpdateRequest.builder()
                                .newLabels(List.of("production"))
                                .build())
                        .build()))
                .isNotNull();
    }

    @Test
    @Order(3)
    void fetchUpdatedPromptVersion() {
        assertThat(client.prompts().promptsGet(
                PromptsApi.APIPromptsGetRequest.newBuilder()
                        .promptName(PROMPT_NAME)
                        .label("production")
                        .build()))
                .isNotNull();
    }
}
