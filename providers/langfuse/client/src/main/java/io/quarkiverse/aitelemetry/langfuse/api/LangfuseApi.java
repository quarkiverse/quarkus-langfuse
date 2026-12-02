package io.quarkiverse.aitelemetry.langfuse.api;

import java.time.Duration;
import java.util.ServiceLoader;
import java.util.stream.Collectors;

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
import io.quarkiverse.aitelemetry.langfuse.api.spi.LangfuseApiBuilderFactory;
import io.quarkiverse.aitelemetry.langfuse.api.spi.ServiceLoaderHelper;
import io.quarkiverse.aitelemetry.langfuse.api.trace.TraceApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi;

/**
 * Langfuse API interface. Entry point for all Langfuse operations.
 *
 * <p>
 * Obtain an instance via the {@link #builder()} method, which uses {@link ServiceLoader}
 * to discover the implementation on the classpath:
 *
 * <pre>{@code
 * LangfuseApi api = LangfuseApi.builder()
 *         .username("pk-lf-...")
 *         .password("sk-lf-...")
 *         .url("https://cloud.langfuse.com")
 *         .build();
 *
 * HealthResponse health = api.health().healthHealth();
 * }</pre>
 *
 * @author Eric Deandrea
 * @see LangfuseApiBuilder
 * @see LangfuseApiBuilderFactory
 */
public interface LangfuseApi {

    /**
     * Returns the Health API for checking the status of the Langfuse server.
     *
     * @return the {@link HealthApi} instance
     */
    HealthApi health();

    /** @return the async Health API */
    io.quarkiverse.aitelemetry.langfuse.api.health.async.HealthApi asyncHealth();

    /** @return the Annotation Queues API */
    AnnotationQueuesApi annotationQueues();

    /** @return the async Annotation Queues API */
    io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.async.AnnotationQueuesApi asyncAnnotationQueues();

    /** @return the Blob Storage Integrations API */
    BlobStorageIntegrationsApi blobStorageIntegrations();

    /** @return the async Blob Storage Integrations API */
    io.quarkiverse.aitelemetry.langfuse.api.blobStorageIntegrations.async.BlobStorageIntegrationsApi asyncBlobStorageIntegrations();

    /** @return the Comments API */
    CommentsApi comments();

    /** @return the async Comments API */
    io.quarkiverse.aitelemetry.langfuse.api.comments.async.CommentsApi asyncComments();

    /** @return the Dataset Items API */
    DatasetItemsApi datasetItems();

    /** @return the async Dataset Items API */
    io.quarkiverse.aitelemetry.langfuse.api.datasetItems.async.DatasetItemsApi asyncDatasetItems();

    /** @return the Datasets API */
    DatasetsApi datasets();

    /** @return the async Datasets API */
    io.quarkiverse.aitelemetry.langfuse.api.datasets.async.DatasetsApi asyncDatasets();

    /** @return the Evaluation Rules API */
    EvaluationRulesApi evaluationRules();

    /** @return the async Evaluation Rules API */
    io.quarkiverse.aitelemetry.langfuse.api.evaluationRules.async.EvaluationRulesApi asyncEvaluationRules();

    /** @return the Evaluators API */
    EvaluatorsApi evaluators();

    /** @return the async Evaluators API */
    io.quarkiverse.aitelemetry.langfuse.api.evaluators.async.EvaluatorsApi asyncEvaluators();

    /** @return the Experiments API */
    ExperimentsApi experiments();

    /** @return the async Experiments API */
    io.quarkiverse.aitelemetry.langfuse.api.experiments.async.ExperimentsApi asyncExperiments();

    /** @return the Feedback API */
    FeedbackApi feedback();

    /** @return the async Feedback API */
    io.quarkiverse.aitelemetry.langfuse.api.feedback.async.FeedbackApi asyncFeedback();

    /** @return the LLM Connections API */
    LlmConnectionsApi llmConnections();

    /** @return the async LLM Connections API */
    io.quarkiverse.aitelemetry.langfuse.api.llmConnections.async.LlmConnectionsApi asyncLlmConnections();

    /** @return the Media API */
    MediaApi media();

    /** @return the async Media API */
    io.quarkiverse.aitelemetry.langfuse.api.media.async.MediaApi asyncMedia();

    /** @return the Metrics API */
    MetricsApi metrics();

    /** @return the async Metrics API */
    io.quarkiverse.aitelemetry.langfuse.api.metrics.async.MetricsApi asyncMetrics();

    /** @return the Models API */
    ModelsApi models();

    /** @return the async Models API */
    io.quarkiverse.aitelemetry.langfuse.api.models.async.ModelsApi asyncModels();

    /** @return the Observations API */
    ObservationsApi observations();

    /** @return the async Observations API */
    io.quarkiverse.aitelemetry.langfuse.api.observations.async.ObservationsApi asyncObservations();

    /** @return the OpenTelemetry API */
    OpentelemetryApi opentelemetry();

    /** @return the async OpenTelemetry API */
    io.quarkiverse.aitelemetry.langfuse.api.opentelemetry.async.OpentelemetryApi asyncOpentelemetry();

    /** @return the Organizations API */
    OrganizationsApi organizations();

    /** @return the async Organizations API */
    io.quarkiverse.aitelemetry.langfuse.api.organizations.async.OrganizationsApi asyncOrganizations();

    /** @return the Projects API */
    ProjectsApi projects();

    /** @return the async Projects API */
    io.quarkiverse.aitelemetry.langfuse.api.projects.async.ProjectsApi asyncProjects();

    /** @return the Prompt Version API */
    PromptVersionApi promptVersion();

    /** @return the async Prompt Version API */
    io.quarkiverse.aitelemetry.langfuse.api.promptVersion.async.PromptVersionApi asyncPromptVersion();

    /** @return the Prompts API */
    PromptsApi prompts();

    /** @return the async Prompts API */
    io.quarkiverse.aitelemetry.langfuse.api.prompts.async.PromptsApi asyncPrompts();

    /** @return the SCIM API */
    ScimApi scim();

    /** @return the async SCIM API */
    io.quarkiverse.aitelemetry.langfuse.api.scim.async.ScimApi asyncScim();

    /** @return the Score Configs API */
    ScoreConfigsApi scoreConfigs();

    /** @return the async Score Configs API */
    io.quarkiverse.aitelemetry.langfuse.api.scoreConfigs.async.ScoreConfigsApi asyncScoreConfigs();

    /** @return the Scores API */
    ScoresApi scores();

    /** @return the async Scores API */
    io.quarkiverse.aitelemetry.langfuse.api.scores.async.ScoresApi asyncScores();

    /** @return the Skills API */
    SkillsApi skills();

    /** @return the async Skills API */
    io.quarkiverse.aitelemetry.langfuse.api.skills.async.SkillsApi asyncSkills();

    /** @return the Trace API */
    TraceApi trace();

    /** @return the async Trace API */
    io.quarkiverse.aitelemetry.langfuse.api.trace.async.TraceApi asyncTrace();

    /** @return the Unstable Dashboard Widgets API */
    UnstableDashboardWidgetsApi unstableDashboardWidgets();

    /** @return the async Unstable Dashboard Widgets API */
    io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.async.UnstableDashboardWidgetsApi asyncUnstableDashboardWidgets();

    /** @return the Unstable Dashboards API */
    UnstableDashboardsApi unstableDashboards();

    /** @return the async Unstable Dashboards API */
    io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.async.UnstableDashboardsApi asyncUnstableDashboards();

    /**
     * Creates a builder for constructing a {@link LangfuseApi} instance.
     *
     * <p>
     * Uses {@link ServiceLoader} to discover exactly one {@link LangfuseApiBuilderFactory}
     * on the classpath. If no factory is found, an {@link IllegalStateException} is thrown indicating
     * a missing implementation dependency. If multiple factories are found, an
     * {@link IllegalStateException} is thrown listing the conflicting implementations.
     *
     * @param <T> the concrete {@link LangfuseApi} implementation type
     * @param <B> the concrete builder type
     * @return a builder instance for constructing a {@link LangfuseApi}
     * @throws IllegalStateException if zero or more than one factory is found on the classpath
     */
    static <T extends LangfuseApi, B extends LangfuseApiBuilder<T, B>> B builder() {
        var factories = ServiceLoaderHelper.loadFactories(LangfuseApiBuilderFactory.class);

        if (factories.isEmpty()) {
            throw new IllegalStateException(
                    "No instance of %s found to build a %s instance. You are probably missing a library on your classpath."
                            .formatted(LangfuseApiBuilderFactory.class.getName(), LangfuseApiBuilder.class.getName()));
        }

        if (factories.size() > 1) {
            throw new IllegalStateException(
                    "Multiple instances of %s found to build a %s instance: [%s]"
                            .formatted(
                                    LangfuseApiBuilderFactory.class.getName(),
                                    LangfuseApiBuilder.class.getName(),
                                    factories.stream().map(f -> f.getClass().getName()).collect(Collectors.joining(", "))));
        }

        return factories.iterator()
                .next()
                .getBuilder();
    }

    /**
     * Builder interface for constructing {@link LangfuseApi} implementations.
     *
     * <p>
     * Implementations of this interface are provided by client libraries (e.g. {@code langfuse-java-client}).
     * Downstream frameworks such as Spring or Quarkus may provide their own implementations using
     * their preferred HTTP and serialization stacks.
     *
     * @author Eric Deandrea
     * @param <T> the concrete {@link LangfuseApi} implementation type being built
     * @param <B> the concrete builder type (for fluent method chaining)
     */
    interface LangfuseApiBuilder<T extends LangfuseApi, B extends LangfuseApiBuilder<T, B>> {
        @SuppressWarnings("unchecked")
        default B self() {
            return (B) this;
        }

        /**
         * Sets the username (Langfuse public key) for Basic authentication.
         *
         * @param username the Langfuse public key
         * @return this builder for method chaining
         */
        B username(String username);

        /**
         * Sets the password (Langfuse secret key) for Basic authentication.
         *
         * @param password the Langfuse secret key
         * @return this builder for method chaining
         */
        B password(String password);

        /**
         * Sets the base URL of the Langfuse server.
         *
         * @param url the base URL (e.g. {@code "https://cloud.langfuse.com"})
         * @return this builder for method chaining
         */
        B url(String url);

        /**
         * Sets the read timeout for HTTP requests.
         *
         * @param readTimeout the read timeout duration
         * @return this builder for method chaining
         */
        B readTimeout(Duration readTimeout);

        /**
         * Adds a custom HTTP header to be sent with every request.
         *
         * @param name the header name
         * @param value the header value
         * @return this builder for method chaining
         */
        B addHeader(String name, String value);

        /**
         * Enables logging of HTTP requests. Equivalent to {@code logRequests(true)}.
         *
         * @return this builder for method chaining
         */
        default B logRequests() {
            return logRequests(true);
        }

        /**
         * Configures whether HTTP request logging is enabled.
         *
         * @param logRequests {@code true} to enable request logging; {@code false} to disable it
         * @return this builder for method chaining
         */
        B logRequests(boolean logRequests);

        /**
         * Enables logging of HTTP responses. Equivalent to {@code logResponses(true)}.
         *
         * @return this builder for method chaining
         */
        default B logResponses() {
            return logResponses(true);
        }

        /**
         * Configures whether HTTP response logging is enabled.
         *
         * @param logResponses {@code true} to enable response logging; {@code false} to disable it
         * @return this builder for method chaining
         */
        B logResponses(boolean logResponses);

        /**
         * Enables pretty-printing of JSON in logged requests and responses.
         * Equivalent to {@code prettyPrint(true)}.
         *
         * @return this builder for method chaining
         */
        default B prettyPrint() {
            return prettyPrint(true);
        }

        /**
         * Configures whether JSON in logged requests and responses is pretty-printed.
         *
         * @param prettyPrint {@code true} to enable pretty-printing; {@code false} for compact output
         * @return this builder for method chaining
         */
        B prettyPrint(boolean prettyPrint);

        /**
         * Builds and returns a configured {@link LangfuseApi} instance.
         *
         * @return a new {@link LangfuseApi} instance
         */
        T build();
    }
}
