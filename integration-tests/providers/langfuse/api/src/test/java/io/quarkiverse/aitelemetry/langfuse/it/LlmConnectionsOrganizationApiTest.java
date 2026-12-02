package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsDeleteOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsListOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsUpsertOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.LlmAdapter;
import io.quarkiverse.aitelemetry.langfuse.api.model.UpsertLlmConnectionRequest;
import io.quarkus.test.junit.QuarkusTest;

@Disabled("Requires an organization-scoped API key")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class LlmConnectionsOrganizationApiTest {

    private static String connectionId;

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void upsertLlmConnection() {
        // Create an LLM connection with a dummy key — the key doesn't need to be valid
        assertThat(client.llmConnections().llmConnectionsUpsertOrganization(
                APILlmConnectionsUpsertOrganizationRequest.newBuilder()
                        .upsertLlmConnectionRequest(UpsertLlmConnectionRequest.builder()
                                .provider("test-org-provider")
                                .adapter(LlmAdapter.OPENAI)
                                .secretKey("sk-test-dummy-key-for-integration-tests")
                                .withDefaultModels(true)
                                .build())
                        .build()))
                .satisfies(connection -> {
                    assertThat(connection.getId()).isNotBlank();
                    assertThat(connection.getProvider()).isEqualTo("test-org-provider");
                    assertThat(connection.getAdapter()).isEqualTo("openai");
                    // Secret key should be masked in the response
                    assertThat(connection.getDisplaySecretKey()).isNotBlank();
                    connectionId = connection.getId();
                });
    }

    @Test
    @Order(2)
    void listLlmConnectionsContainsCreated() {
        assertThat(client.llmConnections().llmConnectionsListOrganization(
                APILlmConnectionsListOrganizationRequest.newBuilder()
                        .build()))
                .satisfies(list -> assertThat(list.getData())
                        .isNotEmpty()
                        .anyMatch(c -> connectionId.equals(c.getId())));
    }

    @Test
    @Order(3)
    void deleteLlmConnection() {
        assertThat(client.llmConnections().llmConnectionsDeleteOrganization(
                APILlmConnectionsDeleteOrganizationRequest.newBuilder()
                        .id(connectionId)
                        .build()))
                .isNotNull();
    }
}
