package ma.aboulhoda.campings.userservice.keycloak;

import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ServiceUnavailableException;
import ma.aboulhoda.campings.userservice.keycloak.dto.RoleRepresentation;
import ma.aboulhoda.campings.userservice.keycloak.dto.TokenResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Minimal client for the Keycloak Admin REST API, authenticated with the user-service
 * service account (client credentials grant).
 */
@Component
public class KeycloakAdminClient {

    private final RestClient restClient;
    private final KeycloakProperties properties;

    public KeycloakAdminClient(RestClient.Builder restClientBuilder, KeycloakProperties properties) {
        this.restClient = restClientBuilder.baseUrl(properties.serverUrl()).build();
        this.properties = properties;
    }

    /** Creates an enabled user with a password and realm roles, and returns the Keycloak user id. */
    public String createUser(String firstName, String lastName, String email, String password, List<KeycloakRole> roles) {
        String token = adminToken();
        Map<String, Object> body = Map.of(
                "username", email,
                "email", email,
                "firstName", firstName,
                "lastName", lastName,
                "enabled", true,
                "emailVerified", false,
                "credentials", List.of(Map.of("type", "password", "value", password, "temporary", false)));
        ResponseEntity<Void> response;
        try {
            response = restClient.post()
                    .uri("/admin/realms/{realm}/users", properties.realm())
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().isSameCodeAs(HttpStatus.CONFLICT)) {
                throw new ConflictException("The email is already taken");
            }
            throw unavailable(e);
        } catch (RestClientException e) {
            throw unavailable(e);
        }
        String userId = idFromLocation(response.getHeaders().getLocation());
        roles.forEach(role -> assignRealmRole(token, userId, role));
        return userId;
    }

    public void assignRealmRole(String userId, KeycloakRole role) {
        assignRealmRole(adminToken(), userId, role);
    }

    public void deleteUser(String userId) {
        try {
            restClient.delete()
                    .uri("/admin/realms/{realm}/users/{id}", properties.realm(), userId)
                    .headers(h -> h.setBearerAuth(adminToken()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw unavailable(e);
        }
    }

    private void assignRealmRole(String token, String userId, KeycloakRole role) {
        try {
            RoleRepresentation representation = restClient.get()
                    .uri("/admin/realms/{realm}/roles/{role}", properties.realm(), role.name())
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .body(RoleRepresentation.class);
            restClient.post()
                    .uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", properties.realm(), userId)
                    .headers(h -> h.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(List.of(representation))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw unavailable(e);
        }
    }

    private String adminToken() {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", properties.clientId());
        form.add("client_secret", properties.clientSecret());
        try {
            TokenResponse token = restClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", properties.realm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(TokenResponse.class);
            if (token == null || token.accessToken() == null) {
                throw new ServiceUnavailableException("Keycloak did not return an access token.");
            }
            return token.accessToken();
        } catch (RestClientException e) {
            throw unavailable(e);
        }
    }

    private static String idFromLocation(URI location) {
        if (location == null) {
            throw new ServiceUnavailableException("Keycloak did not return the new user's location.");
        }
        String path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private static ServiceUnavailableException unavailable(Exception cause) {
        return new ServiceUnavailableException("The identity provider is unavailable: " + cause.getMessage());
    }
}
