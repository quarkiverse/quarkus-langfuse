package io.quarkiverse.aitelemetry.langfuse.client;

import static java.util.stream.Collectors.joining;
import static java.util.stream.StreamSupport.stream;

import java.util.Optional;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;

import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.client.api.ClientLogger;

import io.vertx.core.Handler;
import io.vertx.core.MultiMap;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.HttpClientRequest;
import io.vertx.core.http.HttpClientResponse;
import io.vertx.core.json.DecodeException;
import io.vertx.core.json.EncodeException;
import io.vertx.core.json.Json;

public final class LangfuseClientLogger implements ClientLogger {
    private static final Logger LOG = Logger.getLogger(LangfuseClientLogger.class);

    private final boolean logRequests;
    private final boolean logResponses;
    private final boolean prettyPrint;
    private int bodySize;

    public LangfuseClientLogger(boolean logRequests, boolean logResponses, boolean prettyPrint) {
        this.logRequests = logRequests;
        this.logResponses = logResponses;
        this.prettyPrint = prettyPrint;
    }

    @Override
    public void setBodySize(int bodySize) {
        this.bodySize = bodySize;
    }

    @Override
    public void logRequest(HttpClientRequest request, Buffer body, boolean omitBody) {
        if (logRequests && LOG.isInfoEnabled()) {
            try {
                LOG.infof("Request:\n- method: %s\n- url: %s\n- headers: %s\n- body: %s", request.getMethod(),
                        request.absoluteURI(), inOneLine(request.headers()), bodyToString(body));
            } catch (Exception e) {
                LOG.warn("Failed to log request", e);
            }
        }
    }

    @Override
    public void logResponse(HttpClientResponse response, boolean redirect) {
        if (logResponses && LOG.isInfoEnabled()) {
            response.bodyHandler(new Handler<>() {
                @Override
                public void handle(Buffer body) {
                    try {
                        var bodyString = Optional.ofNullable(response.getHeader(HttpHeaders.CONTENT_TYPE))
                                .map(MediaType::valueOf)
                                .filter(contentType -> contentType.isCompatible(MediaType.APPLICATION_JSON_TYPE))
                                .map(contentType -> bodyToString(body))
                                .orElse("===BINARY DATA===");

                        LOG.infof("Response:\n- status code: %s\n- headers: %s\n- body: %s", response.statusCode(),
                                inOneLine(response.headers()), bodyString);
                    } catch (Exception e) {
                        LOG.warn("Failed to log response", e);
                    }
                }
            });
        }
    }

    private String bodyToString(Buffer body) {
        if (body == null) {
            return "";
        } else if ((this.bodySize <= 0) || !this.prettyPrint) {
            return body.toString();
        }

        return prettyPrint(body);
    }

    private static String prettyPrint(Buffer body) {
        try {
            return Json.encodePrettily(body.toJsonValue());
        } catch (DecodeException | EncodeException e) {
            return body.toString();
        }
    }

    private String inOneLine(MultiMap headers) {
        return stream(headers.spliterator(), false)
                .map(header -> "[%s: %s]".formatted(header.getKey(),
                        shouldMaskHeaderValue(header.getKey()) ? maskHeaderValue(header.getValue()) : header.getValue()))
                .collect(joining(", "));
    }

    private static boolean shouldMaskHeaderValue(String headerName) {
        return HttpHeaders.AUTHORIZATION.equals(headerName);
    }

    private static String maskHeaderValue(String apiKeyHeaderValue) {
        try {
            if (apiKeyHeaderValue.length() <= 4) {
                return apiKeyHeaderValue;
            }

            return apiKeyHeaderValue.substring(0, 2)
                    + "..."
                    + apiKeyHeaderValue.substring(apiKeyHeaderValue.length() - 2);
        } catch (Exception e) {
            return "Failed to mask the value.";
        }
    }
}
