package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import java.util.concurrent.CompletionStage;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardWidgetRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidget;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidgetList;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDeleteDashboardWidgetResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableUpdateDashboardWidgetRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsDeleteRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsGetRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsListRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsUpdateRequest;

public interface QuarkusUnstableDashboardWidgetsAsyncApi
        extends io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.async.UnstableDashboardWidgetsApi {

    /**
     * Create a dashboard widget.
     */
    @POST
    @Path("/api/public/unstable/dashboard-widgets")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsCreate(
            UnstableCreateDashboardWidgetRequest unstableCreateDashboardWidgetRequest);

    /**
     * Create a dashboard widget.
     */
    @Override
    default CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsCreate(
            APIUnstableDashboardWidgetsCreateRequest apiRequest) {
        return unstableDashboardWidgetsCreate(apiRequest.unstableCreateDashboardWidgetRequest());
    }

    /**
     * Delete a dashboard widget.
     */
    @DELETE
    @Path("/api/public/unstable/dashboard-widgets/{widgetId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<UnstableDeleteDashboardWidgetResponse> unstableDashboardWidgetsDelete(
            @PathParam("widgetId") String widgetId);

    /**
     * Delete a dashboard widget.
     */
    @Override
    default CompletionStage<UnstableDeleteDashboardWidgetResponse> unstableDashboardWidgetsDelete(
            APIUnstableDashboardWidgetsDeleteRequest apiRequest) {
        return unstableDashboardWidgetsDelete(apiRequest.widgetId());
    }

    /**
     * Get a dashboard widget by id.
     */
    @GET
    @Path("/api/public/unstable/dashboard-widgets/{widgetId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsGet(
            @PathParam("widgetId") String widgetId);

    /**
     * Get a dashboard widget by id.
     */
    @Override
    default CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsGet(
            APIUnstableDashboardWidgetsGetRequest apiRequest) {
        return unstableDashboardWidgetsGet(apiRequest.widgetId());
    }

    /**
     * List dashboard widgets in the project.
     */
    @GET
    @Path("/api/public/unstable/dashboard-widgets")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<UnstableDashboardWidgetList> unstableDashboardWidgetsList(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * List dashboard widgets in the project.
     */
    @Override
    default CompletionStage<UnstableDashboardWidgetList> unstableDashboardWidgetsList(
            APIUnstableDashboardWidgetsListRequest apiRequest) {
        return unstableDashboardWidgetsList(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Update a dashboard widget.
     */
    @PATCH
    @Path("/api/public/unstable/dashboard-widgets/{widgetId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsUpdate(
            @PathParam("widgetId") String widgetId,
            UnstableUpdateDashboardWidgetRequest unstableUpdateDashboardWidgetRequest);

    /**
     * Update a dashboard widget.
     */
    @Override
    default CompletionStage<UnstableDashboardWidget> unstableDashboardWidgetsUpdate(
            APIUnstableDashboardWidgetsUpdateRequest apiRequest) {
        return unstableDashboardWidgetsUpdate(apiRequest.widgetId(),
                apiRequest.unstableUpdateDashboardWidgetRequest());
    }

}
