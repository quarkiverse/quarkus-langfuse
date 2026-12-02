package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoreConfigRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScoreConfig;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScoreConfigs;
import io.quarkiverse.aitelemetry.langfuse.api.model.UpdateScoreConfigRequest;

/**
 * Langfuse ScoreConfigs API
 */
public interface QuarkusScoreConfigsApi extends io.quarkiverse.aitelemetry.langfuse.api.scoreConfigs.ScoreConfigsApi {

    /**
     * Create a score configuration (config).
     */
    @POST
    @Path("/api/public/score-configs")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    ScoreConfig scoreConfigsCreate(
            CreateScoreConfigRequest createScoreConfigRequest);

    /**
     * Create a score configuration (config).
     */
    @Override
    default ScoreConfig scoreConfigsCreate(APIScoreConfigsCreateRequest apiRequest) {
        return scoreConfigsCreate(apiRequest.createScoreConfigRequest());
    }

    /**
     * Get all score configs
     */
    @GET
    @Path("/api/public/score-configs")
    @Produces(MediaType.APPLICATION_JSON)
    ScoreConfigs scoreConfigsGet(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * Get all score configs
     */
    @Override
    default ScoreConfigs scoreConfigsGet(APIScoreConfigsGetRequest apiRequest) {
        return scoreConfigsGet(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Get a score config
     */
    @GET
    @Path("/api/public/score-configs/{configId}")
    @Produces(MediaType.APPLICATION_JSON)
    ScoreConfig scoreConfigsGetById(
            @PathParam("configId") String configId);

    /**
     * Get a score config
     */
    @Override
    default ScoreConfig scoreConfigsGetById(APIScoreConfigsGetByIdRequest apiRequest) {
        return scoreConfigsGetById(apiRequest.configId());
    }

    /**
     * Update a score config
     */
    @PATCH
    @Path("/api/public/score-configs/{configId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    ScoreConfig scoreConfigsUpdate(
            @PathParam("configId") String configId,
            UpdateScoreConfigRequest updateScoreConfigRequest);

    /**
     * Update a score config
     */
    @Override
    default ScoreConfig scoreConfigsUpdate(APIScoreConfigsUpdateRequest apiRequest) {
        return scoreConfigsUpdate(apiRequest.configId(), apiRequest.updateScoreConfigRequest());
    }

}
