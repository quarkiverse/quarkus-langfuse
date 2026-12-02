package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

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

import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardPlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboard;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardList;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardPlacement;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDeleteDashboardPlacementResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDeleteDashboardResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableUpdateDashboardPlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableUpdateDashboardRequest;

/**
 * Langfuse Unstable Dashboards API
 */
public interface QuarkusUnstableDashboardsApi
        extends io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi {

    /**
     * Add a placement to a dashboard.
     */
    @POST
    @Path("/api/public/unstable/dashboards/{dashboardId}/placements")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboardPlacement unstableDashboardsAddPlacement(
            @PathParam("dashboardId") String dashboardId,
            UnstableCreateDashboardPlacementRequest unstableCreateDashboardPlacementRequest);

    /**
     * Add a placement to a dashboard.
     */
    @Override
    default UnstableDashboardPlacement unstableDashboardsAddPlacement(
            APIUnstableDashboardsAddPlacementRequest apiRequest) {
        return unstableDashboardsAddPlacement(apiRequest.dashboardId(),
                apiRequest.unstableCreateDashboardPlacementRequest());
    }

    /**
     * Create a dashboard.
     */
    @POST
    @Path("/api/public/unstable/dashboards")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboard unstableDashboardsCreate(
            UnstableCreateDashboardRequest unstableCreateDashboardRequest);

    /**
     * Create a dashboard.
     */
    @Override
    default UnstableDashboard unstableDashboardsCreate(APIUnstableDashboardsCreateRequest apiRequest) {
        return unstableDashboardsCreate(apiRequest.unstableCreateDashboardRequest());
    }

    /**
     * Delete a dashboard.
     */
    @DELETE
    @Path("/api/public/unstable/dashboards/{dashboardId}")
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDeleteDashboardResponse unstableDashboardsDelete(
            @PathParam("dashboardId") String dashboardId);

    /**
     * Delete a dashboard.
     */
    @Override
    default UnstableDeleteDashboardResponse unstableDashboardsDelete(
            APIUnstableDashboardsDeleteRequest apiRequest) {
        return unstableDashboardsDelete(apiRequest.dashboardId());
    }

    /**
     * Remove a placement from a dashboard.
     */
    @DELETE
    @Path("/api/public/unstable/dashboards/{dashboardId}/placements/{placementId}")
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDeleteDashboardPlacementResponse unstableDashboardsDeletePlacement(
            @PathParam("dashboardId") String dashboardId,
            @PathParam("placementId") String placementId);

    /**
     * Remove a placement from a dashboard.
     */
    @Override
    default UnstableDeleteDashboardPlacementResponse unstableDashboardsDeletePlacement(
            APIUnstableDashboardsDeletePlacementRequest apiRequest) {
        return unstableDashboardsDeletePlacement(apiRequest.dashboardId(), apiRequest.placementId());
    }

    /**
     * Get a dashboard by id.
     */
    @GET
    @Path("/api/public/unstable/dashboards/{dashboardId}")
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboard unstableDashboardsGet(
            @PathParam("dashboardId") String dashboardId);

    /**
     * Get a dashboard by id.
     */
    @Override
    default UnstableDashboard unstableDashboardsGet(APIUnstableDashboardsGetRequest apiRequest) {
        return unstableDashboardsGet(apiRequest.dashboardId());
    }

    /**
     * List dashboards in the project.
     */
    @GET
    @Path("/api/public/unstable/dashboards")
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboardList unstableDashboardsList(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * List dashboards in the project.
     */
    @Override
    default UnstableDashboardList unstableDashboardsList(APIUnstableDashboardsListRequest apiRequest) {
        return unstableDashboardsList(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Update a dashboard.
     */
    @PATCH
    @Path("/api/public/unstable/dashboards/{dashboardId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboard unstableDashboardsUpdate(
            @PathParam("dashboardId") String dashboardId,
            UnstableUpdateDashboardRequest unstableUpdateDashboardRequest);

    /**
     * Update a dashboard.
     */
    @Override
    default UnstableDashboard unstableDashboardsUpdate(APIUnstableDashboardsUpdateRequest apiRequest) {
        return unstableDashboardsUpdate(apiRequest.dashboardId(), apiRequest.unstableUpdateDashboardRequest());
    }

    /**
     * Update a placement on a dashboard.
     */
    @PATCH
    @Path("/api/public/unstable/dashboards/{dashboardId}/placements/{placementId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    UnstableDashboardPlacement unstableDashboardsUpdatePlacement(
            @PathParam("dashboardId") String dashboardId,
            @PathParam("placementId") String placementId,
            UnstableUpdateDashboardPlacementRequest unstableUpdateDashboardPlacementRequest);

    /**
     * Update a placement on a dashboard.
     */
    @Override
    default UnstableDashboardPlacement unstableDashboardsUpdatePlacement(
            APIUnstableDashboardsUpdatePlacementRequest apiRequest) {
        return unstableDashboardsUpdatePlacement(apiRequest.dashboardId(), apiRequest.placementId(),
                apiRequest.unstableUpdateDashboardPlacementRequest());
    }

}
