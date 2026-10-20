package ma.aboulhoda.campings.messagingservice.message.converter;

import ma.aboulhoda.campings.messagingservice.message.Message;
import ma.aboulhoda.campings.messagingservice.message.dto.response.MessageDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class MessageConverter {

    public MessageDto convert(Message message) {
        MessageDto dto = new MessageDto();
        BeanUtils.copyProperties(message, dto);
        dto.setConversationId(message.getConversation().getId());
        return dto;
    }
}
