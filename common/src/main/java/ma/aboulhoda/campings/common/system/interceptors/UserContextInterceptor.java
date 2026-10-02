package ma.aboulhoda.campings.common.system.interceptors;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class UserContextInterceptor implements HandlerInterceptor {
    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_EMAIL = "X-User-Email";
    public static final String HEADER_USER_ROLES = "X-User-Roles";

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String userId = request.getHeader(HEADER_USER_ID);
        if (!StringUtils.hasText(userId)) {
            return true;
        }
        String roles = request.getHeader(HEADER_USER_ROLES);
        Set<String> userRoles = Set.of(StringUtils.tokenizeToStringArray(roles == null ? "" : roles, ","));
        UserContextHolder.setUserInfo(new UserInfo(userId, request.getHeader(HEADER_USER_EMAIL), userRoles));
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) {
        UserContextHolder.clear();
    }
}
