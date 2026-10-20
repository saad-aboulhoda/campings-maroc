package ma.aboulhoda.campings.messagingservice.message.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MessageCreateRequestDto {
    @NotBlank(message = "The message is required")
    @Size(max = 2000, message = "The message cannot be more than 2000 characters")
    private String content;
}
