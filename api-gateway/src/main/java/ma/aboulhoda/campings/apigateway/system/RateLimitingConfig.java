package ma.aboulhoda.campings.apigateway.system;

import ma.aboulhoda.campings.apigateway.security.UserContextRelayFilter;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import reactor.core.publisher.Mono;

@Configuration
public class RateLimitingConfig {

    /** Rate limiting by client IP address. */
    @Bean
    @Primary
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String forwardedFor = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            if (forwardedFor != null && !forwardedFor.isBlank()) {
                return Mono.just(forwardedFor.split(",")[0].trim());
            }
            var remoteAddress = exchange.getRequest().getRemoteAddress();
            return Mono.just(remoteAddress == null ? "unknown" : remoteAddress.getAddress().getHostAddress());
        };
    }

    /** Rate limiting by authenticated user, falling back to the client IP for anonymous calls. */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst(UserContextRelayFilter.HEADER_USER_ID);
            return userId != null ? Mono.just(userId) : ipKeyResolver().resolve(exchange);
        };
    }
}
