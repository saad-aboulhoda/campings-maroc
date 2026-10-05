package ma.aboulhoda.campings.userservice.user.dto.request;

import ma.aboulhoda.campings.userservice.user.util.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateRequestDto {
    @NotBlank(message = "The first name is required")
    @Size(max = 100, message = "The first name cannot be more than 100 characters")
    private String firstName;
    @NotBlank(message = "The last name is required")
    @Size(max = 100, message = "The last name cannot be more than 100 characters")
    private String lastName;
    @NotBlank(message = "The email is required")
    @Email(message = "The email is not valid")
    private String email;
    @NotBlank(message = "The password is required")
    @Size(min = 8, max = 72, message = "The password must be between 8 and 72 characters")
    private String password;
    @NotNull(message = "The account type is required")
    private AccountType accountType;
}
