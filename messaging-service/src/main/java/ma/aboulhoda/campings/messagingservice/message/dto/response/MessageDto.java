package ma.aboulhoda.campings.messagingservice.message.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageDto {
    private String id;
    private String conversationId;
    private String senderId;
    private String content;
    private LocalDateTime createdAt;
}
