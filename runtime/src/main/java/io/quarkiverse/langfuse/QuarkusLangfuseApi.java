package io.quarkiverse.langfuse;

import java.time.Duration;

import io.quarkiverse.langfuse.api.LangfuseApi;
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
import io.quarkiverse.langfuse.client.QuarkusLangfuseAsyncClient;
import io.quarkiverse.langfuse.client.QuarkusLangfuseClient;
import io.quarkiverse.langfuse.config.LangfuseConfig;

public class QuarkusLangfuseApi implements LangfuseApi {
    private final QuarkusLangfuseClient client;
    private final QuarkusLangfuseAsyncClient asyncClient;
    private final LangfuseConfig config;

    private QuarkusLangfuseApi(QuarkusLangfuseApiBuilder builder) {
        this.client = builder.client;
        this.asyncClient = builder.asyncClient;
        this.config = builder.config;
    }

    public static QuarkusLangfuseApiBuilder builder() {
        return new QuarkusLangfuseApiBuilder();
    }

    @Override
    public HealthApi health() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.health.async.HealthApi asyncHealth() {
        return this.asyncClient;
    }

    @Override
    public AnnotationQueuesApi annotationQueues() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.annotationQueues.async.AnnotationQueuesApi asyncAnnotationQueues() {
        return this.asyncClient;
    }

    @Override
    public BlobStorageIntegrationsApi blobStorageIntegrations() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.blobStorageIntegrations.async.BlobStorageIntegrationsApi asyncBlobStorageIntegrations() {
        return this.asyncClient;
    }

    @Override
    public CommentsApi comments() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.comments.async.CommentsApi asyncComments() {
        return this.asyncClient;
    }

    @Override
    public DatasetItemsApi datasetItems() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.datasetItems.async.DatasetItemsApi asyncDatasetItems() {
        return this.asyncClient;
    }

    @Override
    public DatasetsApi datasets() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.datasets.async.DatasetsApi asyncDatasets() {
        return this.asyncClient;
    }

    @Override
    public EvaluationRulesApi evaluationRules() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.evaluationRules.async.EvaluationRulesApi asyncEvaluationRules() {
        return this.asyncClient;
    }

    @Override
    public EvaluatorsApi evaluators() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.evaluators.async.EvaluatorsApi asyncEvaluators() {
        return this.asyncClient;
    }

    @Override
    public ExperimentsApi experiments() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.experiments.async.ExperimentsApi asyncExperiments() {
        return this.asyncClient;
    }

    @Override
    public FeedbackApi feedback() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.feedback.async.FeedbackApi asyncFeedback() {
        return this.asyncClient;
    }

    @Override
    public LlmConnectionsApi llmConnections() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.llmConnections.async.LlmConnectionsApi asyncLlmConnections() {
        return this.asyncClient;
    }

    @Override
    public MediaApi media() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.media.async.MediaApi asyncMedia() {
        return this.asyncClient;
    }

    @Override
    public MetricsApi metrics() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.metrics.async.MetricsApi asyncMetrics() {
        return this.asyncClient;
    }

    @Override
    public ModelsApi models() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.models.async.ModelsApi asyncModels() {
        return this.asyncClient;
    }

    @Override
    public ObservationsApi observations() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.observations.async.ObservationsApi asyncObservations() {
        return this.asyncClient;
    }

    @Override
    public OpentelemetryApi opentelemetry() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.opentelemetry.async.OpentelemetryApi asyncOpentelemetry() {
        return this.asyncClient;
    }

    @Override
    public OrganizationsApi organizations() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.organizations.async.OrganizationsApi asyncOrganizations() {
        return this.asyncClient;
    }

    @Override
    public ProjectsApi projects() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.projects.async.ProjectsApi asyncProjects() {
        return this.asyncClient;
    }

    @Override
    public PromptVersionApi promptVersion() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.promptVersion.async.PromptVersionApi asyncPromptVersion() {
        return this.asyncClient;
    }

    @Override
    public PromptsApi prompts() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.prompts.async.PromptsApi asyncPrompts() {
        return this.asyncClient;
    }

    @Override
    public ScimApi scim() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.scim.async.ScimApi asyncScim() {
        return this.asyncClient;
    }

    @Override
    public ScoreConfigsApi scoreConfigs() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.scoreConfigs.async.ScoreConfigsApi asyncScoreConfigs() {
        return this.asyncClient;
    }

    @Override
    public ScoresApi scores() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.scores.async.ScoresApi asyncScores() {
        return this.asyncClient;
    }

    @Override
    public SkillsApi skills() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.skills.async.SkillsApi asyncSkills() {
        return this.asyncClient;
    }

    @Override
    public TraceApi trace() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.trace.async.TraceApi asyncTrace() {
        return this.asyncClient;
    }

    @Override
    public UnstableDashboardWidgetsApi unstableDashboardWidgets() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.unstableDashboardWidgets.async.UnstableDashboardWidgetsApi asyncUnstableDashboardWidgets() {
        return this.asyncClient;
    }

    @Override
    public UnstableDashboardsApi unstableDashboards() {
        return this.client;
    }

    @Override
    public io.quarkiverse.langfuse.api.unstableDashboards.async.UnstableDashboardsApi asyncUnstableDashboards() {
        return this.asyncClient;
    }

    public static class QuarkusLangfuseApiBuilder implements LangfuseApiBuilder<QuarkusLangfuseApi, QuarkusLangfuseApiBuilder> {
        private QuarkusLangfuseClient client;
        private QuarkusLangfuseAsyncClient asyncClient;
        private LangfuseConfig config;

        private QuarkusLangfuseApiBuilder() {
        }

        public QuarkusLangfuseApiBuilder client(QuarkusLangfuseClient client) {
            this.client = client;
            return this;
        }

        public QuarkusLangfuseApiBuilder asyncClient(QuarkusLangfuseAsyncClient asyncClient) {
            this.asyncClient = asyncClient;
            return this;
        }

        public QuarkusLangfuseApiBuilder config(LangfuseConfig config) {
            this.config = config;
            return this;
        }

        @Override
        public QuarkusLangfuseApiBuilder username(String username) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder password(String password) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder url(String url) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder readTimeout(Duration readTimeout) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder addHeader(String name, String value) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder logRequests(boolean logRequests) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder logResponses(boolean logResponses) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        @Override
        public QuarkusLangfuseApiBuilder prettyPrint(boolean prettyPrint) {
            throw new UnsupportedOperationException("This operation is not supported by the QuarkusLangfuseApi");
        }

        public QuarkusLangfuseApi build() {
            return new QuarkusLangfuseApi(this);
        }
    }
}
