package ma.aboulhoda.campings.common.client.userservice.user.dto.response;

import lombok.Data;

@Data
public class UserInternalDto {
    private String id;
    private String firstName;
    private String lastName;
    private String avatarUrl;
}
