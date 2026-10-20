package ma.aboulhoda.campings.messagingservice.conversation.converter;

import ma.aboulhoda.campings.common.client.userservice.user.UserClientService;
import ma.aboulhoda.campings.common.client.userservice.user.dto.response.UserInternalDto;
import ma.aboulhoda.campings.messagingservice.conversation.Conversation;
import ma.aboulhoda.campings.messagingservice.conversation.dto.response.ConversationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Converts conversations and enriches them with participant names, in one call to user-service per page.
 */
@Component
@RequiredArgsConstructor
public class ConversationConverter {
    private final UserClientService userClient;

    public ConversationDto convert(Conversation conversation) {
        return convert(conversation, userClient.findByIds(Set.of(conversation.getCamperId(), conversation.getHostId())));
    }

    public Page<ConversationDto> convert(Page<Conversation> conversations) {
        Set<String> userIds = new HashSet<>();
        conversations.forEach(c -> {
            userIds.add(c.getCamperId());
            userIds.add(c.getHostId());
        });
        Map<String, UserInternalDto> users = userClient.findByIds(userIds);
        return conversations.map(c -> convert(c, users));
    }

    private ConversationDto convert(Conversation conversation, Map<String, UserInternalDto> users) {
        ConversationDto dto = new ConversationDto();
        BeanUtils.copyProperties(conversation, dto);
        dto.setCamper(users.getOrDefault(conversation.getCamperId(), placeholder(conversation.getCamperId())));
        dto.setHost(users.getOrDefault(conversation.getHostId(), placeholder(conversation.getHostId())));
        return dto;
    }

    /** Used when user-service is unreachable: the conversation still loads, without names. */
    private static UserInternalDto placeholder(String id) {
        UserInternalDto user = new UserInternalDto();
        user.setId(id);
        return user;
    }
}
