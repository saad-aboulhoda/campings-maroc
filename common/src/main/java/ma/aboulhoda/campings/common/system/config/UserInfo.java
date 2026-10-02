package ma.aboulhoda.campings.common.system.config;

import java.util.Set;

public record UserInfo(String userId, String email, Set<String> roles) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
