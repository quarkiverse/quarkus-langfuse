package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import io.quarkiverse.aitelemetry.langfuse.api.LangfuseApi;
import io.quarkiverse.aitelemetry.langfuse.api.model.DeleteMembershipRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.MembershipRequest;
import io.quarkiverse.aitelemetry.langfuse.api.model.MembershipRole;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi.APIOrganizationsDeleteOrganizationMembershipRequest;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi.APIOrganizationsDeleteProjectMembershipRequest;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi.APIOrganizationsGetProjectMembershipsRequest;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi.APIOrganizationsUpdateOrganizationMembershipRequest;
import io.quarkiverse.aitelemetry.langfuse.api.organizations.OrganizationsApi.APIOrganizationsUpdateProjectMembershipRequest;
import io.quarkus.test.junit.QuarkusTest;

@Disabled("Requires org-admin role")
@QuarkusTest
class OrganizationsApiAsyncTest {

    @Inject
    LangfuseApi client;

    @Test
    void listOrganizationApiKeys() {
        assertThat(client.asyncOrganizations().organizationsGetOrganizationApiKeys())
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getApiKeys()).isNotNull());
    }

    @Test
    void listOrganizationMemberships() {
        assertThat(client.asyncOrganizations().organizationsGetOrganizationMemberships())
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMemberships()).isNotNull());
    }

    @Test
    void listOrganizationProjects() {
        assertThat(client.asyncOrganizations().organizationsGetOrganizationProjects())
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getProjects()).isNotNull());
    }

    @Test
    void getProjectMemberships() {
        assertThat(client.asyncOrganizations().organizationsGetProjectMemberships(
                APIOrganizationsGetProjectMembershipsRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMemberships()).isNotNull());
    }

    @Test
    void updateOrganizationMembership() {
        assertThat(client.asyncOrganizations().organizationsUpdateOrganizationMembership(
                APIOrganizationsUpdateOrganizationMembershipRequest.newBuilder()
                        .membershipRequest(MembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .role(MembershipRole.MEMBER)
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getUserId()).isNotBlank());
    }

    @Test
    void updateProjectMembership() {
        assertThat(client.asyncOrganizations().organizationsUpdateProjectMembership(
                APIOrganizationsUpdateProjectMembershipRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .membershipRequest(MembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .role(MembershipRole.MEMBER)
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getUserId()).isNotBlank());
    }

    @Test
    void deleteOrganizationMembership() {
        assertThat(client.asyncOrganizations().organizationsDeleteOrganizationMembership(
                APIOrganizationsDeleteOrganizationMembershipRequest.newBuilder()
                        .deleteMembershipRequest(DeleteMembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }

    @Test
    void deleteProjectMembership() {
        assertThat(client.asyncOrganizations().organizationsDeleteProjectMembership(
                APIOrganizationsDeleteProjectMembershipRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .deleteMembershipRequest(DeleteMembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .build())
                        .build()))
                .succeedsWithin(Duration.ofSeconds(5))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }
}
