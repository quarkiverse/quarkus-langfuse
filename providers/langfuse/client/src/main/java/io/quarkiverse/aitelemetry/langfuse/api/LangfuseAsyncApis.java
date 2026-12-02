package io.quarkiverse.aitelemetry.langfuse.api;

import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.async.AnnotationQueuesApi;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.async.BlobStorageIntegrationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.comments.async.CommentsApi;
import io.quarkiverse.aitelemetry.langfuse.api.datasetItems.async.DatasetItemsApi;
import io.quarkiverse.aitelemetry.langfuse.api.datasets.async.DatasetsApi;
import io.quarkiverse.aitelemetry.langfuse.api.evaluationRules.async.EvaluationRulesApi;
import io.quarkiverse.aitelemetry.langfuse.api.evaluators.async.EvaluatorsApi;
import io.quarkiverse.aitelemetry.langfuse.api.experiments.async.ExperimentsApi;
import io.quarkiverse.aitelemetry.langfuse.api.feedback.async.FeedbackApi;
import io.quarkiverse.aitelemetry.langfuse.api.health.async.HealthApi;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.async.LlmConnectionsApi;
import io.quarkiverse.aitelemetry.langfuse.api.media.async.MediaApi;
import io.quarkiverse.aitelemetry.langfuse.api.metrics.async.MetricsApi;
import io.quarkiverse.aitelemetry.langfuse.api.models.async.ModelsApi;
import io.quarkiverse.aitelemetry.langfuse.api.observations.async.ObservationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.opentelemetry.async.OpentelemetryApi;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.async.OrganizationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.projects.async.ProjectsApi;
import io.quarkiverse.aitelemetry.langfuse.api.promptVersion.async.PromptVersionApi;
import io.quarkiverse.aitelemetry.langfuse.api.prompts.async.PromptsApi;
import io.quarkiverse.aitelemetry.langfuse.api.scim.async.ScimApi;
import io.quarkiverse.aitelemetry.langfuse.api.scoreConfigs.async.ScoreConfigsApi;
import io.quarkiverse.aitelemetry.langfuse.api.scores.async.ScoresApi;
import io.quarkiverse.aitelemetry.langfuse.api.skills.async.SkillsApi;
import io.quarkiverse.aitelemetry.langfuse.api.trace.async.TraceApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.async.UnstableDashboardWidgetsApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.async.UnstableDashboardsApi;

public interface LangfuseAsyncApis extends
        AnnotationQueuesApi,
        BlobStorageIntegrationsApi,
        CommentsApi,
        DatasetItemsApi,
        DatasetsApi,
        EvaluationRulesApi,
        EvaluatorsApi,
        ExperimentsApi,
        FeedbackApi,
        HealthApi,
        LlmConnectionsApi,
        MediaApi,
        MetricsApi,
        ModelsApi,
        ObservationsApi,
        OpentelemetryApi,
        OrganizationsApi,
        ProjectsApi,
        PromptVersionApi,
        PromptsApi,
        ScimApi,
        ScoreConfigsApi,
        ScoresApi,
        SkillsApi,
        TraceApi,
        UnstableDashboardWidgetsApi,
        UnstableDashboardsApi {
}
