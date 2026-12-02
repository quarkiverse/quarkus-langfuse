package io.quarkiverse.aitelemetry.langfuse.client.jaxrs;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import io.quarkiverse.aitelemetry.langfuse.api.model.Comment;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateCommentRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.CreateCommentResponse;
import io.quarkiverse.aitelemetry.langfuse.api.model.GetCommentsResponse;

/**
 * Langfuse Comments API
 */
public interface QuarkusCommentsApi extends io.quarkiverse.aitelemetry.langfuse.api.comments.CommentsApi {

    /**
     * Create a comment. Comments may be attached to different object types (trace, observation, session, prompt).
     */
    @POST
    @Path("/api/public/comments")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    CreateCommentResponse commentsCreate(
            CreateCommentRequest createCommentRequest);

    /**
     * Create a comment. Comments may be attached to different object types (trace, observation, session, prompt).
     */
    @Override
    default CreateCommentResponse commentsCreate(APICommentsCreateRequest apiRequest) {
        return commentsCreate(apiRequest.createCommentRequest());
    }

    /**
     * Get all comments
     */
    @GET
    @Path("/api/public/comments")
    @Produces(MediaType.APPLICATION_JSON)
    GetCommentsResponse commentsGet(
            @QueryParam("page") Integer page,
            @QueryParam("limit") Integer limit,
            @QueryParam("objectType") String objectType,
            @QueryParam("objectId") String objectId,
            @QueryParam("authorUserId") String authorUserId);

    /**
     * Get all comments
     */
    @Override
    default GetCommentsResponse commentsGet(APICommentsGetRequest apiRequest) {
        return commentsGet(apiRequest.page(), apiRequest.limit(), apiRequest.objectType(), apiRequest.objectId(),
                apiRequest.authorUserId());
    }

    /**
     * Get a comment by id
     */
    @GET
    @Path("/api/public/comments/{commentId}")
    @Produces(MediaType.APPLICATION_JSON)
    Comment commentsGetById(
            @PathParam("commentId") String commentId);

    /**
     * Get a comment by id
     */
    @Override
    default Comment commentsGetById(APICommentsGetByIdRequest apiRequest) {
        return commentsGetById(apiRequest.commentId());
    }

}
