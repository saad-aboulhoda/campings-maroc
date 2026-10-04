package ma.aboulhoda.campings.apigateway.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class UserContextRelayFilterTest {

    private final UserContextRelayFilter filter = new UserContextRelayFilter();

    @Test
    void stripsSpoofedIdentityHeadersFromAnonymousRequests() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/v1/campsites")
                .header("X-User-Id", "someone-else")
                .header("X-User-Roles", "ROLE_ADMIN"));

        ServerWebExchange forwarded = run(exchange, null);

        assertThat(forwarded.getRequest().getHeaders().containsKey("X-User-Id")).isFalse();
        assertThat(forwarded.getRequest().getHeaders().containsKey("X-User-Roles")).isFalse();
    }

    @Test
    void relaysTheIdentityOfTheValidatedToken() {
        var exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/v1/reservations")
                .header("X-User-Id", "someone-else"));
        Jwt jwt = jwt(Map.of("realm_access", Map.of("roles", List.of("HOST", "CAMPER"))));
        var authentication = new JwtAuthenticationToken(jwt, new KeycloakRealmRoleConverter().convert(jwt));

        ServerWebExchange forwarded = run(exchange, authentication);

        var headers = forwarded.getRequest().getHeaders();
        assertThat(headers.get("X-User-Id")).containsExactly("kc-user-1");
        assertThat(headers.getFirst("X-User-Email")).isEqualTo("camper@example.com");
        assertThat(headers.getFirst("X-User-Roles")).isEqualTo("ROLE_CAMPER,ROLE_HOST");
    }

    @Test
    void mapsKeycloakRealmRolesToAuthorities() {
        Jwt jwt = jwt(Map.of("realm_access", Map.of("roles", List.of("CAMPER", "offline_access"))));

        var authorities = new KeycloakRealmRoleConverter().convert(jwt).stream().map(GrantedAuthority::getAuthority).toList();

        assertThat(authorities).containsExactly("ROLE_CAMPER", "ROLE_offline_access");
    }

    @Test
    void tokensWithoutRealmRolesGetNoAuthorities() {
        assertThat(new KeycloakRealmRoleConverter().convert(jwt(Map.of()))).isEmpty();
    }

    private ServerWebExchange run(ServerWebExchange exchange, JwtAuthenticationToken authentication) {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        WebFilterChain chain = forwarded -> {
            captured.set(forwarded);
            return Mono.empty();
        };
        Mono<Void> result = filter.filter(exchange, chain);
        if (authentication != null) {
            result = result.contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
        }
        result.block();
        return captured.get();
    }

    private static Jwt jwt(Map<String, Object> extraClaims) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("kc-user-1")
                .claim("email", "camper@example.com")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300));
        extraClaims.forEach(builder::claim);
        return builder.build();
    }
}
