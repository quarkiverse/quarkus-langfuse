package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import java.util.concurrent.CompletionStage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.model.ResourceTypesResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.SchemasResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScimCreateUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScimUser;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScimUsersListResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.ServiceProviderConfig;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimCreateUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimDeleteUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimGetUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimListUsersRequest;

public interface QuarkusScimAsyncApi extends io.quarkiverse.aitelemetry.langfuse.api.scim.async.ScimApi {

    /**
     * Create a new user in the organization
     */
    @POST
    @Path("/api/public/scim/Users")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<ScimUser> scimCreateUser(
            ScimCreateUserRequest scimCreateUserRequest);

    /**
     * Create a new user in the organization
     */
    @Override
    default CompletionStage<ScimUser> scimCreateUser(APIScimCreateUserRequest apiRequest) {
        return scimCreateUser(apiRequest.scimCreateUserRequest());
    }

    /**
     * Remove a user from the organization
     */
    @DELETE
    @Path("/api/public/scim/Users/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<Object> scimDeleteUser(
            @PathParam("userId") String userId);

    /**
     * Remove a user from the organization
     */
    @Override
    default CompletionStage<Object> scimDeleteUser(APIScimDeleteUserRequest apiRequest) {
        return scimDeleteUser(apiRequest.userId());
    }

    /**
     * Get SCIM Resource Types
     */
    @GET
    @Path("/api/public/scim/ResourceTypes")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    CompletionStage<ResourceTypesResponse> scimGetResourceTypes();

    /**
     * Get SCIM Schemas
     */
    @GET
    @Path("/api/public/scim/Schemas")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    CompletionStage<SchemasResponse> scimGetSchemas();

    /**
     * Get SCIM Service Provider Configuration
     */
    @GET
    @Path("/api/public/scim/ServiceProviderConfig")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    CompletionStage<ServiceProviderConfig> scimGetServiceProviderConfig();

    /**
     * Get a specific user by ID
     */
    @GET
    @Path("/api/public/scim/Users/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<ScimUser> scimGetUser(
            @PathParam("userId") String userId);

    /**
     * Get a specific user by ID
     */
    @Override
    default CompletionStage<ScimUser> scimGetUser(APIScimGetUserRequest apiRequest) {
        return scimGetUser(apiRequest.userId());
    }

    /**
     * List users in the organization
     */
    @GET
    @Path("/api/public/scim/Users")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<ScimUsersListResponse> scimListUsers(
            @QueryParam("filter") String filter,
            @QueryParam("startIndex") Integer startIndex,
            @QueryParam("count") Integer count);

    /**
     * List users in the organization
     */
    @Override
    default CompletionStage<ScimUsersListResponse> scimListUsers(APIScimListUsersRequest apiRequest) {
        return scimListUsers(apiRequest.filter(), apiRequest.startIndex(), apiRequest.count());
    }

}
