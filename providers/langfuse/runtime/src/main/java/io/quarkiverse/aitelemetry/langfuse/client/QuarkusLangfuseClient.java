package io.quarkiverse.aitelemetry.langfuse.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApis;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusAnnotationQueuesApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusBlobStorageIntegrationsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusCommentsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusDatasetItemsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusDatasetsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusEvaluationRulesApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusEvaluatorsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusExperimentsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusFeedbackApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusHealthApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusLlmConnectionsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusMediaApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusMetricsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusModelsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusObservationsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusOpentelemetryApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusOrganizationsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusProjectsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusPromptVersionApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusPromptsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScimApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScoreConfigsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScoresApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusSkillsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusTraceApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusUnstableDashboardWidgetsApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusUnstableDashboardsApi;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.rest.client.reactive.ClientBasicAuth;

@Path("/")
@ClientBasicAuth(username = "${" + LangfuseConfig.PUBLIC_KEY + "}", password = "${" + LangfuseConfig.SECRET_KEY + "}")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface QuarkusLangfuseClient extends LangfuseApis,
        QuarkusAnnotationQueuesApi,
        QuarkusBlobStorageIntegrationsApi,
        QuarkusCommentsApi,
        QuarkusDatasetItemsApi,
        QuarkusDatasetsApi,
        QuarkusEvaluationRulesApi,
        QuarkusEvaluatorsApi,
        QuarkusExperimentsApi,
        QuarkusFeedbackApi,
        QuarkusHealthApi,
        QuarkusLlmConnectionsApi,
        QuarkusMediaApi,
        QuarkusMetricsApi,
        QuarkusModelsApi,
        QuarkusObservationsApi,
        QuarkusOpentelemetryApi,
        QuarkusOrganizationsApi,
        QuarkusProjectsApi,
        QuarkusPromptVersionApi,
        QuarkusPromptsApi,
        QuarkusScimApi,
        QuarkusScoreConfigsApi,
        QuarkusScoresApi,
        QuarkusSkillsApi,
        QuarkusTraceApi,
        QuarkusUnstableDashboardWidgetsApi,
        QuarkusUnstableDashboardsApi {

}
