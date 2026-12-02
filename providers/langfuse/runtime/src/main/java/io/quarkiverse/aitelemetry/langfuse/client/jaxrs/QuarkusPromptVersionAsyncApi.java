package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import java.util.concurrent.CompletionStage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.model.Prompt;
import io.quarkiverse.aitelemetry.langfuse.api.model.PromptVersionUpdateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.promptVersion.PromptVersionApi.APIPromptVersionUpdateRequest;

/**
 * Langfuse PromptVersion Async API
 */
public interface QuarkusPromptVersionAsyncApi
        extends io.quarkiverse.aitelemetry.langfuse.api.promptVersion.async.PromptVersionApi {

    /**
     * Update labels for a specific prompt version
     */
    @PATCH
    @Path("/api/public/v2/prompts/{name}/versions/{version}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<Prompt> promptVersionUpdate(
            @PathParam("name") String name,
            @PathParam("version") Integer version,
            PromptVersionUpdateRequest promptVersionUpdateRequest);

    /**
     * Update labels for a specific prompt version
     */
    @Override
    default CompletionStage<Prompt> promptVersionUpdate(APIPromptVersionUpdateRequest apiRequest) {
        return promptVersionUpdate(apiRequest.name(), apiRequest.version(), apiRequest.promptVersionUpdateRequest());
    }

}
