package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import java.util.concurrent.CompletionStage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsDeleteBlobStorageIntegrationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsGetBlobStorageIntegrationStatusRequest;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi.APIBlobStorageIntegrationsUpsertBlobStorageIntegrationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.BlobStorageIntegrationDeletionResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.BlobStorageIntegrationResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.BlobStorageIntegrationStatusResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.BlobStorageIntegrationsResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateBlobStorageIntegrationRequest;

/**
 * Langfuse Blob Storage Integrations Async API
 */
public interface QuarkusBlobStorageIntegrationsAsyncApi
        extends io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.async.BlobStorageIntegrationsApi {

    /**
     * Delete a blob storage integration by ID
     */
    @DELETE
    @Path("/api/public/integrations/blob-storage/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<BlobStorageIntegrationDeletionResponse> blobStorageIntegrationsDeleteBlobStorageIntegration(
            @PathParam("id") String id);

    /**
     * Delete a blob storage integration by ID
     */
    @Override
    default CompletionStage<BlobStorageIntegrationDeletionResponse> blobStorageIntegrationsDeleteBlobStorageIntegration(
            APIBlobStorageIntegrationsDeleteBlobStorageIntegrationRequest apiRequest) {
        return blobStorageIntegrationsDeleteBlobStorageIntegration(apiRequest.id());
    }

    /**
     * Get the sync status of a blob storage integration by integration ID
     */
    @GET
    @Path("/api/public/integrations/blob-storage/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<BlobStorageIntegrationStatusResponse> blobStorageIntegrationsGetBlobStorageIntegrationStatus(
            @PathParam("id") String id);

    /**
     * Get the sync status of a blob storage integration by integration ID
     */
    @Override
    default CompletionStage<BlobStorageIntegrationStatusResponse> blobStorageIntegrationsGetBlobStorageIntegrationStatus(
            APIBlobStorageIntegrationsGetBlobStorageIntegrationStatusRequest apiRequest) {
        return blobStorageIntegrationsGetBlobStorageIntegrationStatus(apiRequest.id());
    }

    /**
     * Get all blob storage integrations for the organization
     */
    @GET
    @Path("/api/public/integrations/blob-storage")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    CompletionStage<BlobStorageIntegrationsResponse> blobStorageIntegrationsGetBlobStorageIntegrations();

    /**
     * Create or update a blob storage integration for a specific project
     */
    @PUT
    @Path("/api/public/integrations/blob-storage")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<BlobStorageIntegrationResponse> blobStorageIntegrationsUpsertBlobStorageIntegration(
            CreateBlobStorageIntegrationRequest createBlobStorageIntegrationRequest);

    /**
     * Create or update a blob storage integration for a specific project
     */
    @Override
    default CompletionStage<BlobStorageIntegrationResponse> blobStorageIntegrationsUpsertBlobStorageIntegration(
            APIBlobStorageIntegrationsUpsertBlobStorageIntegrationRequest apiRequest) {
        return blobStorageIntegrationsUpsertBlobStorageIntegration(apiRequest.createBlobStorageIntegrationRequest());
    }

}
