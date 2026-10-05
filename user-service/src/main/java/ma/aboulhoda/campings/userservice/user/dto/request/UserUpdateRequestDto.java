package ma.aboulhoda.campings.userservice.user.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequestDto {
    @Size(min = 1, max = 100, message = "The first name must be between 1 and 100 characters")
    private String firstName;
    @Size(min = 1, max = 100, message = "The last name must be between 1 and 100 characters")
    private String lastName;
    @Size(max = 32, message = "The phone number cannot be more than 32 characters")
    private String phone;
    @Size(max = 512, message = "The avatar URL cannot be more than 512 characters")
    private String avatarUrl;
}
