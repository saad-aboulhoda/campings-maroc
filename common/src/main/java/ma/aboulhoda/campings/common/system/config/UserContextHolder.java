package ma.aboulhoda.campings.common.system.config;

import ma.aboulhoda.campings.common.system.exception.UnauthorizedException;
import org.springframework.core.NamedThreadLocal;

/**
 * Holds the caller identity that the API gateway forwards as X-User-* headers.
 */
public final class UserContextHolder {

    private static final NamedThreadLocal<UserInfo> USER_INFO = new NamedThreadLocal<>("User Context");

    private UserContextHolder() {
    }

    public static void setUserInfo(UserInfo userInfo) {
        USER_INFO.set(userInfo);
    }

    public static UserInfo getUserInfo() {
        UserInfo userInfo = USER_INFO.get();
        if (userInfo == null) {
            throw new UnauthorizedException("Authentication is required to access this resource.");
        }
        return userInfo;
    }

    public static String userId() {
        return getUserInfo().userId();
    }

    public static boolean isAuthenticated() {
        return USER_INFO.get() != null;
    }

    public static boolean isAdmin() {
        UserInfo userInfo = USER_INFO.get();
        return userInfo != null && userInfo.hasRole(Roles.ADMIN);
    }

    public static void clear() {
        USER_INFO.remove();
    }
}
