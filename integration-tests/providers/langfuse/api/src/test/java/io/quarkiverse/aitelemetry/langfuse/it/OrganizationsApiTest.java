package io.quarkiverse.aitelemetry.langfuse.it;

import static org.assertj.core.api.Assertions.assertThat;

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
class OrganizationsApiTest {

    @Inject
    LangfuseApi client;

    @Test
    void listOrganizationApiKeys() {
        assertThat(client.organizations().organizationsGetOrganizationApiKeys())
                .satisfies(response -> assertThat(response.getApiKeys()).isNotNull());
    }

    @Test
    void listOrganizationMemberships() {
        assertThat(client.organizations().organizationsGetOrganizationMemberships())
                .satisfies(response -> assertThat(response.getMemberships()).isNotNull());
    }

    @Test
    void listOrganizationProjects() {
        assertThat(client.organizations().organizationsGetOrganizationProjects())
                .satisfies(response -> assertThat(response.getProjects()).isNotNull());
    }

    @Test
    void getProjectMemberships() {
        assertThat(client.organizations().organizationsGetProjectMemberships(
                APIOrganizationsGetProjectMembershipsRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .build()))
                .satisfies(response -> assertThat(response.getMemberships()).isNotNull());
    }

    @Test
    void updateOrganizationMembership() {
        assertThat(client.organizations().organizationsUpdateOrganizationMembership(
                APIOrganizationsUpdateOrganizationMembershipRequest.newBuilder()
                        .membershipRequest(MembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .role(MembershipRole.MEMBER)
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getUserId()).isNotBlank());
    }

    @Test
    void updateProjectMembership() {
        assertThat(client.organizations().organizationsUpdateProjectMembership(
                APIOrganizationsUpdateProjectMembershipRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .membershipRequest(MembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .role(MembershipRole.MEMBER)
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getUserId()).isNotBlank());
    }

    @Test
    void deleteOrganizationMembership() {
        assertThat(client.organizations().organizationsDeleteOrganizationMembership(
                APIOrganizationsDeleteOrganizationMembershipRequest.newBuilder()
                        .deleteMembershipRequest(DeleteMembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }

    @Test
    void deleteProjectMembership() {
        assertThat(client.organizations().organizationsDeleteProjectMembership(
                APIOrganizationsDeleteProjectMembershipRequest.newBuilder()
                        .projectId("langfuse-dev-project")
                        .deleteMembershipRequest(DeleteMembershipRequest.builder()
                                .userId("placeholder-user-id")
                                .build())
                        .build()))
                .satisfies(response -> assertThat(response.getMessage()).isNotBlank());
    }
}
