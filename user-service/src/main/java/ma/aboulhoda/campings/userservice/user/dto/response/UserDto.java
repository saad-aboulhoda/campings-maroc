package ma.aboulhoda.campings.userservice.user.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;

@Data
public class UserDto {
    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String avatarUrl;
    /** Roles from the caller's token. Only filled for the caller's own profile. */
    private Set<String> roles;
    private LocalDateTime createdAt;
}
