package io.quarkiverse.langfuse.api;

import io.quarkiverse.langfuse.api.annotationQueues.async.AnnotationQueuesApi;
import io.quarkiverse.langfuse.api.blobStorageIntegrations.async.BlobStorageIntegrationsApi;
import io.quarkiverse.langfuse.api.comments.async.CommentsApi;
import io.quarkiverse.langfuse.api.datasetItems.async.DatasetItemsApi;
import io.quarkiverse.langfuse.api.datasets.async.DatasetsApi;
import io.quarkiverse.langfuse.api.evaluationRules.async.EvaluationRulesApi;
import io.quarkiverse.langfuse.api.evaluators.async.EvaluatorsApi;
import io.quarkiverse.langfuse.api.experiments.async.ExperimentsApi;
import io.quarkiverse.langfuse.api.feedback.async.FeedbackApi;
import io.quarkiverse.langfuse.api.health.async.HealthApi;
import io.quarkiverse.langfuse.api.llmConnections.async.LlmConnectionsApi;
import io.quarkiverse.langfuse.api.media.async.MediaApi;
import io.quarkiverse.langfuse.api.metrics.async.MetricsApi;
import io.quarkiverse.langfuse.api.models.async.ModelsApi;
import io.quarkiverse.langfuse.api.observations.async.ObservationsApi;
import io.quarkiverse.langfuse.api.opentelemetry.async.OpentelemetryApi;
import io.quarkiverse.langfuse.api.organizations.async.OrganizationsApi;
import io.quarkiverse.langfuse.api.projects.async.ProjectsApi;
import io.quarkiverse.langfuse.api.promptVersion.async.PromptVersionApi;
import io.quarkiverse.langfuse.api.prompts.async.PromptsApi;
import io.quarkiverse.langfuse.api.scim.async.ScimApi;
import io.quarkiverse.langfuse.api.scoreConfigs.async.ScoreConfigsApi;
import io.quarkiverse.langfuse.api.scores.async.ScoresApi;
import io.quarkiverse.langfuse.api.skills.async.SkillsApi;
import io.quarkiverse.langfuse.api.trace.async.TraceApi;
import io.quarkiverse.langfuse.api.unstableDashboardWidgets.async.UnstableDashboardWidgetsApi;
import io.quarkiverse.langfuse.api.unstableDashboards.async.UnstableDashboardsApi;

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
