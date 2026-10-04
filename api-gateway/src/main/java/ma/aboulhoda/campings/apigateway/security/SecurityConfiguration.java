package ma.aboulhoda.campings.apigateway.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * The gateway is an OAuth2 resource server for the Keycloak realm: it validates access tokens,
 * applies role rules, then relays the caller identity to the services.
 */
@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private static final String BASE_URL = "/v1";
    private static final String HOST = "HOST";
    private static final String ADMIN = "ADMIN";

    private final UserContextRelayFilter userContextRelayFilter;
    private final RestApiAuthenticationEntryPoint restApiAuthenticationEntryPoint;

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(exchange -> exchange
                        // Sign-up is public; logging in happens on Keycloak itself
                        .pathMatchers(HttpMethod.POST, BASE_URL + "/users").permitAll()
                        // Listings: anyone can browse, only hosts can publish and edit
                        .pathMatchers(HttpMethod.GET, BASE_URL + "/campsites/**").permitAll()
                        .pathMatchers(HttpMethod.POST, BASE_URL + "/campsites/**").hasRole(HOST)
                        .pathMatchers(HttpMethod.PUT, BASE_URL + "/campsites/**", BASE_URL + "/units/**").hasRole(HOST)
                        .pathMatchers(HttpMethod.PATCH, BASE_URL + "/campsites/**", BASE_URL + "/units/**").hasRole(HOST)
                        .pathMatchers(HttpMethod.DELETE, BASE_URL + "/campsites/**", BASE_URL + "/units/**").hasRole(HOST)
                        // Host-side reservation views
                        .pathMatchers(BASE_URL + "/reservations/host/**").hasRole(HOST)
                        .pathMatchers(BASE_URL + "/admin/**").hasRole(ADMIN)
                        .pathMatchers("/actuator/health/**", "/fallback").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(keycloakAuthenticationConverter()))
                        .authenticationEntryPoint(restApiAuthenticationEntryPoint))
                .exceptionHandling(handling -> handling.authenticationEntryPoint(restApiAuthenticationEntryPoint))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .cors(Customizer.withDefaults())
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .addFilterAfter(userContextRelayFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    static ReactiveJwtAuthenticationConverterAdapter keycloakAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRealmRoleConverter());
        converter.setPrincipalClaimName("sub");
        return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.allowed-origins:http://localhost:4200}") List<String> allowedOrigins) {
        CorsConfiguration corsConfig = new CorsConfiguration();
        corsConfig.setAllowedOrigins(allowedOrigins);
        corsConfig.setAllowCredentials(true);
        corsConfig.addAllowedMethod("*");
        corsConfig.addAllowedHeader("*");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(BASE_URL + "/**", corsConfig);
        return source;
    }
}
