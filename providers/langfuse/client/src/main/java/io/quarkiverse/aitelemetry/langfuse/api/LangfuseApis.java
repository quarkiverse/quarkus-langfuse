package io.quarkiverse.aitelemetry.langfuse.api;

import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi;
import io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.comments.CommentsApi;
import io.quarkiverse.aitelemetry.langfuse.api.datasetItems.DatasetItemsApi;
import io.quarkiverse.aitelemetry.langfuse.api.datasets.DatasetsApi;
import io.quarkiverse.aitelemetry.langfuse.api.evaluationRules.EvaluationRulesApi;
import io.quarkiverse.aitelemetry.langfuse.api.evaluators.EvaluatorsApi;
import io.quarkiverse.aitelemetry.langfuse.api.experiments.ExperimentsApi;
import io.quarkiverse.aitelemetry.langfuse.api.feedback.FeedbackApi;
import io.quarkiverse.aitelemetry.langfuse.api.health.HealthApi;
import io.quarkiverse.aitelemetry.langfuse.api.llmConnections.LlmConnectionsApi;
import io.quarkiverse.aitelemetry.langfuse.api.media.MediaApi;
import io.quarkiverse.aitelemetry.langfuse.api.metrics.MetricsApi;
import io.quarkiverse.aitelemetry.langfuse.api.models.ModelsApi;
import io.quarkiverse.aitelemetry.langfuse.api.observations.ObservationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.opentelemetry.OpentelemetryApi;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi;
import io.quarkiverse.aitelemetry.langfuse.api.projects.ProjectsApi;
import io.quarkiverse.aitelemetry.langfuse.api.promptVersion.PromptVersionApi;
import io.quarkiverse.aitelemetry.langfuse.api.prompts.PromptsApi;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi;
import io.quarkiverse.aitelemetry.langfuse.api.scoreConfigs.ScoreConfigsApi;
import io.quarkiverse.aitelemetry.langfuse.api.scores.ScoresApi;
import io.quarkiverse.aitelemetry.langfuse.api.skills.SkillsApi;
import io.quarkiverse.aitelemetry.langfuse.api.trace.TraceApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi;

public interface LangfuseApis extends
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
