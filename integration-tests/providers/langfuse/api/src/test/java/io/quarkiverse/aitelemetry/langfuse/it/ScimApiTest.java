package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.ScimCreateUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimCreateUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimDeleteUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimGetUserRequest;
import io.quarkiverse.aitelemetry.langfuse.api.scim.ScimApi.APIScimListUsersRequest;
import io.quarkus.test.junit.QuarkusTest;

@Disabled("Requires org-admin role")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@QuarkusTest
class ScimApiTest {

    private static String userId;

    @Inject
    LangfuseApi client;

    @Test
    @Order(1)
    void getServiceProviderConfig() {
        assertThat(client.scim().scimGetServiceProviderConfig())
                .isNotNull();
    }

    @Test
    @Order(1)
    void getResourceTypes() {
        assertThat(client.scim().scimGetResourceTypes())
                .isNotNull();
    }

    @Test
    @Order(1)
    void getSchemas() {
        assertThat(client.scim().scimGetSchemas())
                .isNotNull();
    }

    @Test
    @Order(1)
    void listUsers() {
        assertThat(client.scim().scimListUsers(
                APIScimListUsersRequest.newBuilder()
                        .build()))
                .satisfies(response -> assertThat(response.getResources()).isNotNull());
    }

    @Test
    @Order(2)
    void createUser() {
        assertThat(client.scim().scimCreateUser(
                APIScimCreateUserRequest.newBuilder()
                        .scimCreateUserRequest(ScimCreateUserRequest.builder()
                                .userName("scim-test-" + UUID.randomUUID().toString().substring(0, 8) + "@example.com")
                                .build())
                        .build()))
                .satisfies(user -> {
                    assertThat(user.getId()).isNotBlank();
                    assertThat(user.getUserName()).isNotBlank();
                    userId = user.getId();
                });
    }

    @Test
    @Order(3)
    void getUser() {
        assertThat(client.scim().scimGetUser(
                APIScimGetUserRequest.newBuilder()
                        .userId(userId)
                        .build()))
                .satisfies(user -> {
                    assertThat(user.getId()).isEqualTo(userId);
                    assertThat(user.getUserName()).isNotBlank();
                });
    }

    @Test
    @Order(4)
    void deleteUser() {
        client.scim().scimDeleteUser(
                APIScimDeleteUserRequest.newBuilder()
                        .userId(userId)
                        .build());
    }
}
