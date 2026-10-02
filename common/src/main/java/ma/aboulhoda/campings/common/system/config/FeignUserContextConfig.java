package ma.aboulhoda.campings.common.system.config;

import ma.aboulhoda.campings.common.system.interceptors.UserContextInterceptor;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Forwards the caller identity on service-to-service calls, so internal endpoints know who is asking.
 */
@Configuration
public class FeignUserContextConfig {

    @Bean
    public RequestInterceptor userContextRequestInterceptor() {
        return template -> {
            try {
                UserInfo userInfo = UserContextHolder.getUserInfo();
                template.header(UserContextInterceptor.HEADER_USER_ID, userInfo.userId());
                if (userInfo.email() != null) {
                    template.header(UserContextInterceptor.HEADER_USER_EMAIL, userInfo.email());
                }
                template.header(UserContextInterceptor.HEADER_USER_ROLES, String.join(",", userInfo.roles()));
            } catch (RuntimeException ignored) {
                // No user on this thread (scheduled task or event handler): call anonymously.
            }
        };
    }
}
