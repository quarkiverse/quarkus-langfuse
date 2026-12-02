package io.quarkiverse.langfuse.api;

import io.quarkiverse.langfuse.api.annotationQueues.AnnotationQueuesApi;
import io.quarkiverse.langfuse.api.blobStorageIntegrations.BlobStorageIntegrationsApi;
import io.quarkiverse.langfuse.api.comments.CommentsApi;
import io.quarkiverse.langfuse.api.datasetItems.DatasetItemsApi;
import io.quarkiverse.langfuse.api.datasets.DatasetsApi;
import io.quarkiverse.langfuse.api.evaluationRules.EvaluationRulesApi;
import io.quarkiverse.langfuse.api.evaluators.EvaluatorsApi;
import io.quarkiverse.langfuse.api.experiments.ExperimentsApi;
import io.quarkiverse.langfuse.api.feedback.FeedbackApi;
import io.quarkiverse.langfuse.api.health.HealthApi;
import io.quarkiverse.langfuse.api.llmConnections.LlmConnectionsApi;
import io.quarkiverse.langfuse.api.media.MediaApi;
import io.quarkiverse.langfuse.api.metrics.MetricsApi;
import io.quarkiverse.langfuse.api.models.ModelsApi;
import io.quarkiverse.langfuse.api.observations.ObservationsApi;
import io.quarkiverse.langfuse.api.opentelemetry.OpentelemetryApi;
import io.quarkiverse.langfuse.api.organizations.OrganizationsApi;
import io.quarkiverse.langfuse.api.projects.ProjectsApi;
import io.quarkiverse.langfuse.api.promptVersion.PromptVersionApi;
import io.quarkiverse.langfuse.api.prompts.PromptsApi;
import io.quarkiverse.langfuse.api.scim.ScimApi;
import io.quarkiverse.langfuse.api.scoreConfigs.ScoreConfigsApi;
import io.quarkiverse.langfuse.api.scores.ScoresApi;
import io.quarkiverse.langfuse.api.skills.SkillsApi;
import io.quarkiverse.langfuse.api.trace.TraceApi;
import io.quarkiverse.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi;
import io.quarkiverse.langfuse.api.unstableDashboards.UnstableDashboardsApi;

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
