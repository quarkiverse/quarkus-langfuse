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

import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesCreateQueueAssignmentRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesCreateQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesCreateQueueRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesDeleteQueueAssignmentRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesDeleteQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesGetQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesGetQueueRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesListQueueItemsRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesListQueuesRequest;
import io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.AnnotationQueuesApi.APIAnnotationQueuesUpdateQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueue;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueAssignmentRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueItem;
import io.quarkiverse.aitelemetry.langfuse.api.model.AnnotationQueueStatus;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateAnnotationQueueAssignmentResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateAnnotationQueueItemRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateAnnotationQueueRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.DeleteAnnotationQueueAssignmentResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.DeleteAnnotationQueueItemResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.PaginatedAnnotationQueueItems;
import io.quarkiverse.aitelemetry.langfuse.api.model.PaginatedAnnotationQueues;
import io.quarkiverse.aitelemetry.langfuse.api.model.UpdateAnnotationQueueItemRequest;

public interface QuarkusAnnotationQueuesAsyncApi
        extends io.quarkiverse.aitelemetry.langfuse.api.annotationQueues.async.AnnotationQueuesApi {

    /**
     * Create an annotation queue
     */
    @POST
    @Path("/api/public/annotation-queues")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<AnnotationQueue> annotationQueuesCreateQueue(
            CreateAnnotationQueueRequest createAnnotationQueueRequest);

    /**
     * Create an annotation queue
     */
    @Override
    default CompletionStage<AnnotationQueue> annotationQueuesCreateQueue(
            APIAnnotationQueuesCreateQueueRequest apiRequest) {
        return annotationQueuesCreateQueue(apiRequest.createAnnotationQueueRequest());
    }

    /**
     * Create an assignment for a user to an annotation queue
     */
    @POST
    @Path("/api/public/annotation-queues/{queueId}/assignments")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<CreateAnnotationQueueAssignmentResponse> annotationQueuesCreateQueueAssignment(
            @PathParam("queueId") String queueId,
            AnnotationQueueAssignmentRequest annotationQueueAssignmentRequest);

    /**
     * Create an assignment for a user to an annotation queue
     */
    @Override
    default CompletionStage<CreateAnnotationQueueAssignmentResponse> annotationQueuesCreateQueueAssignment(
            APIAnnotationQueuesCreateQueueAssignmentRequest apiRequest) {
        return annotationQueuesCreateQueueAssignment(apiRequest.queueId(), apiRequest.annotationQueueAssignmentRequest());
    }

    /**
     * Add an item to an annotation queue
     */
    @POST
    @Path("/api/public/annotation-queues/{queueId}/items")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<AnnotationQueueItem> annotationQueuesCreateQueueItem(
            @PathParam("queueId") String queueId,
            CreateAnnotationQueueItemRequest createAnnotationQueueItemRequest);

    /**
     * Add an item to an annotation queue
     */
    @Override
    default CompletionStage<AnnotationQueueItem> annotationQueuesCreateQueueItem(
            APIAnnotationQueuesCreateQueueItemRequest apiRequest) {
        return annotationQueuesCreateQueueItem(apiRequest.queueId(), apiRequest.createAnnotationQueueItemRequest());
    }

    /**
     * Delete an assignment for a user to an annotation queue
     */
    @DELETE
    @Path("/api/public/annotation-queues/{queueId}/assignments")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<DeleteAnnotationQueueAssignmentResponse> annotationQueuesDeleteQueueAssignment(
            @PathParam("queueId") String queueId,
            AnnotationQueueAssignmentRequest annotationQueueAssignmentRequest);

    /**
     * Delete an assignment for a user to an annotation queue
     */
    @Override
    default CompletionStage<DeleteAnnotationQueueAssignmentResponse> annotationQueuesDeleteQueueAssignment(
            APIAnnotationQueuesDeleteQueueAssignmentRequest apiRequest) {
        return annotationQueuesDeleteQueueAssignment(apiRequest.queueId(), apiRequest.annotationQueueAssignmentRequest());
    }

    /**
     * Remove an item from an annotation queue
     */
    @DELETE
    @Path("/api/public/annotation-queues/{queueId}/items/{itemId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<DeleteAnnotationQueueItemResponse> annotationQueuesDeleteQueueItem(
            @PathParam("queueId") String queueId,
            @PathParam("itemId") String itemId);

    /**
     * Remove an item from an annotation queue
     */
    @Override
    default CompletionStage<DeleteAnnotationQueueItemResponse> annotationQueuesDeleteQueueItem(
            APIAnnotationQueuesDeleteQueueItemRequest apiRequest) {
        return annotationQueuesDeleteQueueItem(apiRequest.queueId(), apiRequest.itemId());
    }

    /**
     * Get an annotation queue by ID
     */
    @GET
    @Path("/api/public/annotation-queues/{queueId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<AnnotationQueue> annotationQueuesGetQueue(
            @PathParam("queueId") String queueId);

    /**
     * Get an annotation queue by ID
     */
    @Override
    default CompletionStage<AnnotationQueue> annotationQueuesGetQueue(APIAnnotationQueuesGetQueueRequest apiRequest) {
        return annotationQueuesGetQueue(apiRequest.queueId());
    }

    /**
     * Get a specific item from an annotation queue
     */
    @GET
    @Path("/api/public/annotation-queues/{queueId}/items/{itemId}")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<AnnotationQueueItem> annotationQueuesGetQueueItem(
            @PathParam("queueId") String queueId,
            @PathParam("itemId") String itemId);

    /**
     * Get a specific item from an annotation queue
     */
    @Override
    default CompletionStage<AnnotationQueueItem> annotationQueuesGetQueueItem(
            APIAnnotationQueuesGetQueueItemRequest apiRequest) {
        return annotationQueuesGetQueueItem(apiRequest.queueId(), apiRequest.itemId());
    }

    /**
     * Get items for a specific annotation queue
     */
    @GET
    @Path("/api/public/annotation-queues/{queueId}/items")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<PaginatedAnnotationQueueItems> annotationQueuesListQueueItems(
            @PathParam("queueId") String queueId,
            @QueryParam("status") AnnotationQueueStatus status,
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * Get items for a specific annotation queue
     */
    @Override
    default CompletionStage<PaginatedAnnotationQueueItems> annotationQueuesListQueueItems(
            APIAnnotationQueuesListQueueItemsRequest apiRequest) {
        return annotationQueuesListQueueItems(apiRequest.queueId(), apiRequest.status(), apiRequest.page(),
                apiRequest.limit());
    }

    /**
     * Get all annotation queues
     */
    @GET
    @Path("/api/public/annotation-queues")
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<PaginatedAnnotationQueues> annotationQueuesListQueues(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit);

    /**
     * Get all annotation queues
     */
    @Override
    default CompletionStage<PaginatedAnnotationQueues> annotationQueuesListQueues(
            APIAnnotationQueuesListQueuesRequest apiRequest) {
        return annotationQueuesListQueues(apiRequest.page(), apiRequest.limit());
    }

    /**
     * Update an annotation queue item
     */
    @PATCH
    @Path("/api/public/annotation-queues/{queueId}/items/{itemId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CompletionStage<AnnotationQueueItem> annotationQueuesUpdateQueueItem(
            @PathParam("queueId") String queueId,
            @PathParam("itemId") String itemId,
            UpdateAnnotationQueueItemRequest updateAnnotationQueueItemRequest);

    /**
     * Update an annotation queue item
     */
    @Override
    default CompletionStage<AnnotationQueueItem> annotationQueuesUpdateQueueItem(
            APIAnnotationQueuesUpdateQueueItemRequest apiRequest) {
        return annotationQueuesUpdateQueueItem(apiRequest.queueId(), apiRequest.itemId(),
                apiRequest.updateAnnotationQueueItemRequest());
    }

}
