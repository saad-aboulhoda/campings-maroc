package ma.aboulhoda.campings.userservice.keycloak;

import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withCreatedEntity;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class KeycloakAdminClientTest {
    private static final String BASE = "http://keycloak.test";
    private static final String TOKEN_JSON = "{\"access_token\":\"admin-token\",\"expires_in\":300}";

    private MockRestServiceServer server;
    private KeycloakAdminClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new KeycloakAdminClient(builder, new KeycloakProperties(BASE, "campings-maroc", "user-service", "secret"));
    }

    private void expectToken() {
        server.expect(requestTo(BASE + "/realms/campings-maroc/protocol/openid-connect/token"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("grant_type=client_credentials")))
                .andRespond(withSuccess(TOKEN_JSON, MediaType.APPLICATION_JSON));
    }

    @Test
    void createUserReturnsTheIdFromTheLocationHeaderAndAssignsRoles() {
        expectToken();
        server.expect(requestTo(BASE + "/admin/realms/campings-maroc/users"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer admin-token"))
                .andExpect(jsonPath("$.username").value("amina@example.com"))
                .andExpect(jsonPath("$.credentials[0].temporary").value(false))
                .andRespond(withCreatedEntity(URI.create(BASE + "/admin/realms/campings-maroc/users/kc-123")));
        server.expect(requestTo(BASE + "/admin/realms/campings-maroc/roles/CAMPER"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"id\":\"role-1\",\"name\":\"CAMPER\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(BASE + "/admin/realms/campings-maroc/users/kc-123/role-mappings/realm"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$[0].name").value("CAMPER"))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        String id = client.createUser("Amina", "Idrissi", "amina@example.com", "s3cret-pass", List.of(KeycloakRole.CAMPER));

        assertThat(id).isEqualTo("kc-123");
        server.verify();
    }

    @Test
    void anExistingKeycloakUserIsAConflict() {
        expectToken();
        server.expect(requestTo(BASE + "/admin/realms/campings-maroc/users"))
                .andRespond(withStatus(HttpStatus.CONFLICT));

        assertThatThrownBy(() -> client.createUser("A", "B", "a@example.com", "s3cret-pass", List.of(KeycloakRole.CAMPER)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void keycloakErrorsBecomeServiceUnavailable() {
        server.expect(requestTo(BASE + "/realms/campings-maroc/protocol/openid-connect/token"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> client.assignRealmRole("kc-1", KeycloakRole.HOST))
                .isInstanceOf(ServiceUnavailableException.class);
    }

    @Test
    void deleteUserCallsTheAdminApi() {
        expectToken();
        server.expect(requestTo(BASE + "/admin/realms/campings-maroc/users/kc-9"))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        client.deleteUser("kc-9");

        server.verify();
    }
}
