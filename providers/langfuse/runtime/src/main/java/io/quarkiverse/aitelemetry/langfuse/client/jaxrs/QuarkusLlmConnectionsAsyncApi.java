package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import java.util.concurrent.CompletionStage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsDeleteOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsDeleteRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsListOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsListRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsUpsertOrganizationRequest;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi.APILlmConnectionsUpsertRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.DeleteLlmConnectionResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.LlmConnection;
import io.quarkiverse.aitelemetry.langfuse.api.model.PaginatedLlmConnections;
import io.quarkiverse.aitelemetry.langfuse.api.model.UpsertLlmConnectionRequest;

/**
 * Langfuse LLM Connections Async API
 */
public interface QuarkusLlmConnectionsAsyncApi
        extends io.quarkiverse.aitelemetry.langfuse.api.llmConnections.async.LlmConnectionsApi {

    /**
     * Delete an LLM connection by id
     */
    @DELETE
    @Path("/api/public/llm-connections/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<DeleteLlmConnectionResponse> llmConnectionsDelete(
            @PathParam("id") String id);

    /**
     * Delete an LLM connection by id
     */
    @Override
    default CompletionStage<DeleteLlmConnectionResponse> llmConnectionsDelete(
            APILlmConnectionsDeleteRequest apiRequest) {
        return llmConnectionsDelete(apiRequest.id());
    }

    /**
     * Get all LLM connections in a project
     */
    @GET
    @Path("/api/public/llm-connections")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<PaginatedLlmConnections> llmConnectionsList(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * Get all LLM connections in a project
     */
    @Override
    default CompletionStage<PaginatedLlmConnections> llmConnectionsList(APILlmConnectionsListRequest apiRequest) {
        return llmConnectionsList(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Create or update an LLM connection
     */
    @PUT
    @Path("/api/public/llm-connections")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<LlmConnection> llmConnectionsUpsert(
            UpsertLlmConnectionRequest upsertLlmConnectionRequest);

    /**
     * Create or update an LLM connection
     */
    @Override
    default CompletionStage<LlmConnection> llmConnectionsUpsert(APILlmConnectionsUpsertRequest apiRequest) {
        return llmConnectionsUpsert(apiRequest.upsertLlmConnectionRequest());
    }

    /**
     * Delete an organization-scoped LLM connection by id
     */
    @DELETE
    @Path("/api/public/organizations/llm-connections/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<DeleteLlmConnectionResponse> llmConnectionsDeleteOrganization(
            @PathParam("id") String id);

    /**
     * Delete an organization-scoped LLM connection by id
     */
    @Override
    default CompletionStage<DeleteLlmConnectionResponse> llmConnectionsDeleteOrganization(
            APILlmConnectionsDeleteOrganizationRequest apiRequest) {
        return llmConnectionsDeleteOrganization(apiRequest.id());
    }

    /**
     * Get all organization-scoped LLM connections
     */
    @GET
    @Path("/api/public/organizations/llm-connections")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<PaginatedLlmConnections> llmConnectionsListOrganization(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * Get all organization-scoped LLM connections
     */
    @Override
    default CompletionStage<PaginatedLlmConnections> llmConnectionsListOrganization(
            APILlmConnectionsListOrganizationRequest apiRequest) {
        return llmConnectionsListOrganization(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Create or update an organization-scoped LLM connection
     */
    @PUT
    @Path("/api/public/organizations/llm-connections")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<LlmConnection> llmConnectionsUpsertOrganization(
            UpsertLlmConnectionRequest upsertLlmConnectionRequest);

    /**
     * Create or update an organization-scoped LLM connection
     */
    @Override
    default CompletionStage<LlmConnection> llmConnectionsUpsertOrganization(
            APILlmConnectionsUpsertOrganizationRequest apiRequest) {
        return llmConnectionsUpsertOrganization(apiRequest.upsertLlmConnectionRequest());
    }

}
