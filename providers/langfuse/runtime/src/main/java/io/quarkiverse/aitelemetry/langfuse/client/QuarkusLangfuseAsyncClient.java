package io.quarkiverse.aitelemetry.langfuse.client;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseAsyncApis;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusAnnotationQueuesAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusBlobStorageIntegrationsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusCommentsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusDatasetItemsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusDatasetsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusEvaluationRulesAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusEvaluatorsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusExperimentsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusFeedbackAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusHealthAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusLlmConnectionsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusMediaAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusMetricsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusModelsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusObservationsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusOpentelemetryAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusOrganizationsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusProjectsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusPromptVersionAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusPromptsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScimAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScoreConfigsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusScoresAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusSkillsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusTraceAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusUnstableDashboardWidgetsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.client.jaxrs.QuarkusUnstableDashboardsAsyncApi;
import io.quarkiverse.aitelemetry.langfuse.config.LangfuseConfig;
import io.quarkus.rest.client.reactive.ClientBasicAuth;

@Path("/")
@ClientBasicAuth(username = "${" + LangfuseConfig.PUBLIC_KEY + "}", password = "${" + LangfuseConfig.SECRET_KEY + "}")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface QuarkusLangfuseAsyncClient extends LangfuseAsyncApis,
        QuarkusAnnotationQueuesAsyncApi,
        QuarkusBlobStorageIntegrationsAsyncApi,
        QuarkusCommentsAsyncApi,
        QuarkusDatasetItemsAsyncApi,
        QuarkusDatasetsAsyncApi,
        QuarkusEvaluationRulesAsyncApi,
        QuarkusEvaluatorsAsyncApi,
        QuarkusExperimentsAsyncApi,
        QuarkusFeedbackAsyncApi,
        QuarkusHealthAsyncApi,
        QuarkusLlmConnectionsAsyncApi,
        QuarkusMediaAsyncApi,
        QuarkusMetricsAsyncApi,
        QuarkusModelsAsyncApi,
        QuarkusObservationsAsyncApi,
        QuarkusOpentelemetryAsyncApi,
        QuarkusOrganizationsAsyncApi,
        QuarkusProjectsAsyncApi,
        QuarkusPromptVersionAsyncApi,
        QuarkusPromptsAsyncApi,
        QuarkusScimAsyncApi,
        QuarkusScoreConfigsAsyncApi,
        QuarkusScoresAsyncApi,
        QuarkusSkillsAsyncApi,
        QuarkusTraceAsyncApi,
        QuarkusUnstableDashboardWidgetsAsyncApi,
        QuarkusUnstableDashboardsAsyncApi {

}
