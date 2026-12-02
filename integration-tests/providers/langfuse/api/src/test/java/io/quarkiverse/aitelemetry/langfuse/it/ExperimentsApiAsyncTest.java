package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.datasetItems.DatasetItemsApi.APIDatasetItemsCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.datasets.DatasetsApi.APIDatasetsCreateRequest;
import io.quarkiverse.aitelemetry.langfuse.api.experiments.ExperimentsApi.APIExperimentsListItemsRequest;
import io.quarkiverse.aitelemetry.langfuse.api.experiments.ExperimentsApi.APIExperimentsListRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateDatasetItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateDatasetRequest;
import io.quarkus.test.junit.QuarkusTest;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class ExperimentsApiAsyncTest {

    private static final OffsetDateTime TEST_START = OffsetDateTime.now();
    private static final String DATASET_NAME = "test-async-experiments-dataset-" + UUID.randomUUID();
    private static final String TRACE_ID = UUID.randomUUID().toString().replace("-", "");

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void setupDatasetAndExperiment() {
        // Create dataset and trace to populate the experiments endpoint
        client.datasets().datasetsCreate(
                APIDatasetsCreateRequest.newBuilder()
                        .createDatasetRequest(CreateDatasetRequest.builder()
                                .name(DATASET_NAME)
                                .build())
                        .build());

        var item = client.datasetItems().datasetItemsCreate(
                APIDatasetItemsCreateRequest.newBuilder()
                        .createDatasetItemRequest(CreateDatasetItemRequest.builder()
                                .datasetName(DATASET_NAME)
                                .input(Map.of("question", "What is an async experiment?"))
                                .build())
                        .build());

        assertThat(item.getId()).isNotBlank();

        // Ingest trace via OTel so the experiments list has a recent observation to work with
        OtelTestHelper.ingestTrace(client, TRACE_ID, "async-experiment-test-trace");
    }

    @Test
    @Order(2)
    void listExperimentsAsync() {
        assertThat(client.asyncExperiments().experimentsList(
                APIExperimentsListRequest.newBuilder()
                        .fromStartTime(TEST_START.minusMinutes(1))
                        .limit(50)
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> {
                    assertThat(response.getData()).isNotNull();
                    assertThat(response.getMeta()).isNotNull();
                });
    }

    @Test
    @Order(2)
    void listExperimentItemsAsync() {
        assertThat(client.asyncExperiments().experimentsListItems(
                APIExperimentsListItemsRequest.newBuilder()
                        .fromStartTime(TEST_START.minusMinutes(1))
                        .limit(50)
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> {
                    assertThat(response.getData()).isNotNull();
                    assertThat(response.getMeta()).isNotNull();
                });
    }
}
