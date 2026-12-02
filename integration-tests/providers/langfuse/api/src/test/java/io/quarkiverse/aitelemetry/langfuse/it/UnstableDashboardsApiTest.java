package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardWidgetRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateWidgetPlacement;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboard;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidgetChartType;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidgetMetric;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidgetMetricAggregation;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableDashboardWidgetView;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableUpdateDashboardPlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.UnstableUpdateDashboardRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboardWidgets.UnstableDashboardWidgetsApi.APIUnstableDashboardWidgetsCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsAddPlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsDeletePlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsDeleteRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsGetRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsListRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsUpdatePlacementRequest;
import io.quarkiverse.aitelemetry.langfuse.api.unstableDashboards.UnstableDashboardsApi.APIUnstableDashboardsUpdateRequest;
import io.quarkus.test.junit.QuarkusTest;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class UnstableDashboardsApiTest {

    private static final String DASHBOARD_NAME = "test-dashboard-" + UUID.randomUUID().toString().substring(0, 8);
    private static final String UPDATED_DASHBOARD_NAME = "updated-" + DASHBOARD_NAME;
    private static String dashboardId;
    private static String widgetId;
    private static String placementId;

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void createDashboard() {
        assertThat(client.unstableDashboards().unstableDashboardsCreate(
                APIUnstableDashboardsCreateRequest.newBuilder()
                        .unstableCreateDashboardRequest(UnstableCreateDashboardRequest.builder()
                                .name(DASHBOARD_NAME)
                                .description("Test dashboard description")
                                .build())
                        .build()))
                .satisfies(dashboard -> {
                    assertThat(dashboard.getId()).isNotBlank();
                    assertThat(dashboard.getName()).isEqualTo(DASHBOARD_NAME);
                    dashboardId = dashboard.getId();
                });
    }

    @Test
    @Order(1)
    void createWidgetForPlacement() {
        // Create a widget to place on the dashboard
        assertThat(client.unstableDashboardWidgets().unstableDashboardWidgetsCreate(
                APIUnstableDashboardWidgetsCreateRequest.newBuilder()
                        .unstableCreateDashboardWidgetRequest(UnstableCreateDashboardWidgetRequest.builder()
                                .name("placement-test-widget")
                                .view(UnstableDashboardWidgetView.OBSERVATIONS)
                                .dimensions(List.of())
                                .metrics(List.of(UnstableDashboardWidgetMetric.builder()
                                        .measure("latency")
                                        .agg(UnstableDashboardWidgetMetricAggregation.AVG)
                                        .build()))
                                .filters(List.of())
                                .chartType(UnstableDashboardWidgetChartType.LINE_TIME_SERIES)
                                .build())
                        .build()))
                .satisfies(widget -> {
                    assertThat(widget.getId()).isNotBlank();
                    widgetId = widget.getId();
                });
    }

    @Test
    @Order(2)
    void getDashboard() {
        assertThat(client.unstableDashboards().unstableDashboardsGet(
                APIUnstableDashboardsGetRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .build()))
                .extracting(UnstableDashboard::getId, UnstableDashboard::getName)
                .containsExactly(dashboardId, DASHBOARD_NAME);
    }

    @Test
    @Order(2)
    void listDashboards() {
        assertThat(client.unstableDashboards().unstableDashboardsList(
                APIUnstableDashboardsListRequest.newBuilder()
                        .build()))
                .satisfies(list -> assertThat(list.getData())
                        .isNotEmpty()
                        .anyMatch(d -> dashboardId.equals(d.getId())));
    }

    @Test
    @Order(3)
    void addPlacement() {
        // Place the widget on the dashboard grid
        var placement = client.unstableDashboards().unstableDashboardsAddPlacement(
                APIUnstableDashboardsAddPlacementRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .unstableCreateDashboardPlacementRequest(
                                new io.quarkiverse.aitelemetry.langfuse.api.model.UnstableCreateDashboardPlacementRequest(
                                        UnstableCreateWidgetPlacement.builder()
                                                .widgetId(widgetId)
                                                .x(0)
                                                .y(0)
                                                .width(6)
                                                .height(6)
                                                .type(UnstableCreateWidgetPlacement.TypeEnum.WIDGET)
                                                .build()))
                        .build());

        assertThat(placement).isNotNull();
        placementId = placement.getUnstableWidgetPlacement().getId();
        assertThat(placementId).isNotBlank();
    }

    @Test
    @Order(4)
    void updatePlacement() {
        // Move and resize the placement on the grid
        var updated = client.unstableDashboards().unstableDashboardsUpdatePlacement(
                APIUnstableDashboardsUpdatePlacementRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .placementId(placementId)
                        .unstableUpdateDashboardPlacementRequest(UnstableUpdateDashboardPlacementRequest.builder()
                                .x(2)
                                .y(2)
                                .width(8)
                                .height(4)
                                .build())
                        .build());

        assertThat(updated).isNotNull();
    }

    @Test
    @Order(5)
    void deletePlacement() {
        assertThat(client.unstableDashboards().unstableDashboardsDeletePlacement(
                APIUnstableDashboardsDeletePlacementRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .placementId(placementId)
                        .build()))
                .isNotNull();
    }

    @Test
    @Order(6)
    void updateDashboard() {
        assertThat(client.unstableDashboards().unstableDashboardsUpdate(
                APIUnstableDashboardsUpdateRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .unstableUpdateDashboardRequest(UnstableUpdateDashboardRequest.builder()
                                .name(UPDATED_DASHBOARD_NAME)
                                .description("Updated dashboard description")
                                .build())
                        .build()))
                .extracting(UnstableDashboard::getId, UnstableDashboard::getName, UnstableDashboard::getDescription)
                .containsExactly(dashboardId, UPDATED_DASHBOARD_NAME, "Updated dashboard description");
    }

    @Test
    @Order(7)
    void deleteDashboard() {
        assertThat(client.unstableDashboards().unstableDashboardsDelete(
                APIUnstableDashboardsDeleteRequest.newBuilder()
                        .dashboardId(dashboardId)
                        .build()))
                .isNotNull();
    }
}
