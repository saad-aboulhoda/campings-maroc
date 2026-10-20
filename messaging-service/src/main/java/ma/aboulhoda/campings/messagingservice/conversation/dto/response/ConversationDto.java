package ma.aboulhoda.campings.messagingservice.conversation.dto.response;

import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConversationDto {
    private String id;
    private String reservationId;
    private UserInternalDto camper;
    private UserInternalDto host;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}
