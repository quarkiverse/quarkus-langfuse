package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsDeleteBlobStorageIntegrationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsGetBlobStorageIntegrationStatusRequest;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsUpsertBlobStorageIntegrationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateBlobStorageIntegrationRequest;
import io.quarkus.test.junit.QuarkusTest;

@Disabled("Requires org-admin role")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class BlobStorageIntegrationsApiTest {

    private static String integrationId;

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void listBlobStorageIntegrations() {
        assertThat(client.blobStorageIntegrations().blobStorageIntegrationsGetBlobStorageIntegrations())
                .satisfies(response -> assertThat(response.getData()).isNotNull());
    }

    @Test
    @Order(2)
    void upsertBlobStorageIntegration() {
        assertThat(client.blobStorageIntegrations().blobStorageIntegrationsUpsertBlobStorageIntegration(
                APIBlobStorageIntegrationsUpsertBlobStorageIntegrationRequest.newBuilder()
                        .createBlobStorageIntegrationRequest(CreateBlobStorageIntegrationRequest.builder()
                                .bucketName("test-bucket")
                                .region("us-east-1")
                                .accessKeyId("test-key")
                                .secretAccessKey("test-secret")
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getId()).isNotBlank());
    }

    @Test
    @Order(3)
    void getIntegrationStatus() {
        assertThat(client.blobStorageIntegrations().blobStorageIntegrationsGetBlobStorageIntegrationStatus(
                APIBlobStorageIntegrationsGetBlobStorageIntegrationStatusRequest.newBuilder()
                        .id(integrationId)
                        .build()))
                .satisfies(response -> assertThat(response.getId()).isNotBlank());
    }

    @Test
    @Order(4)
    void deleteIntegration() {
        assertThat(client.blobStorageIntegrations().blobStorageIntegrationsDeleteBlobStorageIntegration(
                APIBlobStorageIntegrationsDeleteBlobStorageIntegrationRequest.newBuilder()
                        .id(integrationId)
                        .build()))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }
}
