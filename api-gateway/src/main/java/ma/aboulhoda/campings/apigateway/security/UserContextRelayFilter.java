package ma.aboulhoda.campings.apigateway.security;

import org.springframework.lang.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.stream.Collectors;

/**
 * Forwards the identity of a validated Keycloak token to downstream services as X-User-* headers.
 * Identity headers sent by the client are always removed, so they cannot be spoofed.
 */
@Component
public class UserContextRelayFilter implements WebFilter {
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_EMAIL = "X-User-Email";
    public static final String HEADER_USER_ROLES = "X-User-Roles";

    @Override
    @NonNull
    public Mono<Void> filter(@NonNull ServerWebExchange exchange, @NonNull WebFilterChain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .filter(JwtAuthenticationToken::isAuthenticated)
                .map(authentication -> relay(exchange, authentication))
                .switchIfEmpty(Mono.fromSupplier(() -> relay(exchange, null)))
                .flatMap(chain::filter);
    }

    static ServerWebExchange relay(ServerWebExchange exchange, JwtAuthenticationToken authentication) {
        var request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(HEADER_USER_ID);
                    headers.remove(HEADER_USER_EMAIL);
                    headers.remove(HEADER_USER_ROLES);
                    if (authentication != null) {
                        var jwt = authentication.getToken();
                        headers.set(HEADER_USER_ID, jwt.getSubject());
                        String email = jwt.getClaimAsString("email");
                        if (email != null) {
                            headers.set(HEADER_USER_EMAIL, email);
                        }
                        headers.set(HEADER_USER_ROLES, authentication.getAuthorities().stream()
                                .map(GrantedAuthority::getAuthority)
                                .filter(authority -> authority.startsWith("ROLE_"))
                                .sorted()
                                .collect(Collectors.joining(",")));
                    }
                })
                .build();
        return exchange.mutate().request(request).build();
    }
}
