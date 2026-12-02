package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueue;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueAssignmentRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueObjectType;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueStatus;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateAnnotationQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateAnnotationQueueRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateScoreConfigRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScoreConfigDataType;
import io.quarkiverse.aitelemetry.langfuse.api.model.UpdateAnnotationQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scoreConfigs.ScoreConfigsApi;
import io.quarkus.test.junit.QuarkusTest;

/**
 * Integration tests for the Annotation Queues API.
 *
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class AnnotationQueuesApiTest {

    private static final String QUEUE_NAME = "test-queue-" + UUID.randomUUID().toString().substring(0, 8);
    private static final String TRACE_ID = UUID.randomUUID().toString();
    private static String queueId;
    private static String queueItemId;

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void createQueue() {
        var scoreConfig = client.scoreConfigs().scoreConfigsCreate(
                ScoreConfigsApi.APIScoreConfigsCreateRequest.newBuilder()
                        .createScoreConfigRequest(CreateScoreConfigRequest.builder()
                                .name("queue-cfg-" + UUID.randomUUID().toString().substring(0, 6))
                                .dataType(ScoreConfigDataType.NUMERIC)
                                .minValue(0.0)
                                .maxValue(1.0)
                                .build())
                        .build());

        assertThat(client.annotationQueues().annotationQueuesCreateQueue(
                AnnotationQueuesApi.APIAnnotationQueuesCreateQueueRequest.newBuilder()
                        .createAnnotationQueueRequest(CreateAnnotationQueueRequest.builder()
                                .name(QUEUE_NAME)
                                .description("Test annotation queue")
                                .scoreConfigIds(List.of(scoreConfig.getId()))
                                .build())
                        .build()))
                .satisfies(queue -> {
                    assertThat(queue.getId()).isNotBlank();
                    assertThat(queue.getName()).isEqualTo(QUEUE_NAME);
                    assertThat(queue.getDescription()).isEqualTo("Test annotation queue");
                    assertThat(queue.getCreatedAt()).isNotNull();
                    queueId = queue.getId();
                });
    }

    @Test
    @Order(2)
    void getQueue() {
        assertThat(client.annotationQueues().annotationQueuesGetQueue(
                AnnotationQueuesApi.APIAnnotationQueuesGetQueueRequest.newBuilder()
                        .queueId(queueId)
                        .build()))
                .extracting(AnnotationQueue::getId, AnnotationQueue::getName)
                .containsExactly(queueId, QUEUE_NAME);
    }

    @Test
    @Order(2)
    void listQueues() {
        assertThat(client.annotationQueues().annotationQueuesListQueues(
                AnnotationQueuesApi.APIAnnotationQueuesListQueuesRequest.newBuilder()
                        .build()))
                .satisfies(queues -> {
                    assertThat(queues.getData())
                            .isNotEmpty()
                            .anyMatch(q -> QUEUE_NAME.equals(q.getName()));
                    assertThat(queues.getMeta().getTotalItems()).isGreaterThan(0);
                });
    }

    @Test
    @Order(1)
    void ingestTrace() {
        OtelTestHelper.ingestTrace(client, TRACE_ID, "annotation-queue-test-trace");
    }

    @Test
    @Order(3)
    void createQueueItem() {
        assertThat(client.annotationQueues().annotationQueuesCreateQueueItem(
                AnnotationQueuesApi.APIAnnotationQueuesCreateQueueItemRequest.newBuilder()
                        .queueId(queueId)
                        .createAnnotationQueueItemRequest(CreateAnnotationQueueItemRequest.builder()
                                .objectId(TRACE_ID)
                                .objectType(AnnotationQueueObjectType.TRACE)
                                .build())
                        .build()))
                .satisfies(item -> {
                    assertThat(item.getId()).isNotBlank();
                    assertThat(item.getQueueId()).isEqualTo(queueId);
                    assertThat(item.getObjectId()).isEqualTo(TRACE_ID);
                    assertThat(item.getObjectType()).isEqualTo(AnnotationQueueObjectType.TRACE);
                    assertThat(item.getStatus()).isNotNull();
                    assertThat(item.getCreatedAt()).isNotNull();
                    queueItemId = item.getId();
                });
    }

    @Test
    @Order(4)
    void getQueueItem() {
        assertThat(client.annotationQueues().annotationQueuesGetQueueItem(
                AnnotationQueuesApi.APIAnnotationQueuesGetQueueItemRequest.newBuilder()
                        .queueId(queueId)
                        .itemId(queueItemId)
                        .build()))
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(queueItemId);
                    assertThat(item.getQueueId()).isEqualTo(queueId);
                    assertThat(item.getObjectId()).isEqualTo(TRACE_ID);
                });
    }

    @Test
    @Order(4)
    void listQueueItems() {
        assertThat(client.annotationQueues().annotationQueuesListQueueItems(
                AnnotationQueuesApi.APIAnnotationQueuesListQueueItemsRequest.newBuilder()
                        .queueId(queueId)
                        .build()))
                .satisfies(items -> {
                    assertThat(items.getData())
                            .isNotEmpty()
                            .anyMatch(i -> queueItemId.equals(i.getId()));
                    assertThat(items.getMeta().getTotalItems()).isGreaterThan(0);
                });
    }

    @Test
    @Order(5)
    void updateQueueItem() {
        assertThat(client.annotationQueues().annotationQueuesUpdateQueueItem(
                AnnotationQueuesApi.APIAnnotationQueuesUpdateQueueItemRequest.newBuilder()
                        .queueId(queueId)
                        .itemId(queueItemId)
                        .updateAnnotationQueueItemRequest(UpdateAnnotationQueueItemRequest.builder()
                                .status(AnnotationQueueStatus.COMPLETED)
                                .build())
                        .build()))
                .satisfies(item -> {
                    assertThat(item.getId()).isEqualTo(queueItemId);
                    assertThat(item.getStatus()).isEqualTo(AnnotationQueueStatus.COMPLETED);
                });
    }

    @Disabled("Requires a valid user ID not available via API key auth")
    @Test
    @Order(6)
    void createAndDeleteQueueAssignment() {
        var userId = client.projects().projectsGet().getData().get(0).getOrganization().getId();

        assertThat(client.annotationQueues().annotationQueuesCreateQueueAssignment(
                AnnotationQueuesApi.APIAnnotationQueuesCreateQueueAssignmentRequest.newBuilder()
                        .queueId(queueId)
                        .annotationQueueAssignmentRequest(AnnotationQueueAssignmentRequest.builder()
                                .userId(userId)
                                .build())
                        .build()))
                .satisfies(response -> {
                    assertThat(response.getQueueId()).isEqualTo(queueId);
                    assertThat(response.getUserId()).isEqualTo(userId);
                });

        assertThat(client.annotationQueues().annotationQueuesDeleteQueueAssignment(
                AnnotationQueuesApi.APIAnnotationQueuesDeleteQueueAssignmentRequest.newBuilder()
                        .queueId(queueId)
                        .annotationQueueAssignmentRequest(AnnotationQueueAssignmentRequest.builder()
                                .userId(userId)
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getSuccess()).isTrue());
    }

    @Test
    @Order(7)
    void deleteQueueItem() {
        assertThat(client.annotationQueues().annotationQueuesDeleteQueueItem(
                AnnotationQueuesApi.APIAnnotationQueuesDeleteQueueItemRequest.newBuilder()
                        .queueId(queueId)
                        .itemId(queueItemId)
                        .build()))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }
}
