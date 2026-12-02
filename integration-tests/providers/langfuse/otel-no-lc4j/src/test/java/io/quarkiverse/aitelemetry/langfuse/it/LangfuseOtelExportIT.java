package io.quarkiverse.aitelemetry.langfuse.it;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.is;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.github.tomakehurst.wiremock.WireMockServer;

import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Verifies that the running application, packaged as a JVM jar or as a native executable, ships a span to the Langfuse
 * OTLP ingestion endpoint. This exercises the whole exporter chain the extension builds around the
 * {@code quarkus-opentelemetry} Vert.x sender, which in native mode is the only place its OTel internals are proven
 * reachable: a missing registration shows up as a failed export rather than a compile error.
 */
@QuarkusIntegrationTest
@WithTestResource(LangfuseStubResource.class)
class LangfuseOtelExportIT {
    private static final String SPAN_NAME = "langfuse-it-export-chat";

    @InjectLangfuseStub
    WireMockServer langfuseStub;

    @Test
    void spanIsExportedToLangfuse() {
        given()
                .queryParam("name", SPAN_NAME)
                .when()
                .get("/otel-export")
                .then()
                .statusCode(200)
                .body(is("true"));

        assertThat(this.langfuseStub.findAll(
                postRequestedFor(urlPathEqualTo(LangfuseStubResource.TRACES_PATH))
                        .withHeader("x-langfuse-ingestion-version", equalTo("4"))
                        .withHeader("Content-Type", equalTo("application/x-protobuf"))))
                .singleElement()
                .extracting(request -> new String(request.getBody(), StandardCharsets.ISO_8859_1))
                .asString()
                .contains(SPAN_NAME);
    }
}
