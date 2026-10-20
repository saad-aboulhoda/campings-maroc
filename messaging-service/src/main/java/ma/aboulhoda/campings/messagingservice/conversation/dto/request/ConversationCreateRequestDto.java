package ma.aboulhoda.campings.messagingservice.conversation.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConversationCreateRequestDto {
    @NotBlank(message = "The reservation id is required")
    private String reservationId;
}
