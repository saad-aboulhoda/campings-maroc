package ma.aboulhoda.campings.messagingservice.message;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.messagingservice.conversation.Conversation;
import ma.aboulhoda.campings.messagingservice.conversation.ConversationRepo;
import ma.aboulhoda.campings.messagingservice.conversation.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    private final MessageRepo repo;
    private final ConversationService conversationService;
    private final ConversationRepo conversationRepo;

    @Override
    @Transactional
    public Message send(String conversationId, String content) {
        Conversation conversation = conversationService.findForParticipant(conversationId);
        Message saved = repo.save(Message.builder()
                .conversation(conversation)
                .senderId(UserContextHolder.userId())
                .content(content.strip())
                .build());
        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepo.save(conversation);
        return saved;
    }

    @Override
    public Page<Message> findByConversation(String conversationId, Pageable pageable) {
        conversationService.findForParticipant(conversationId);
        return repo.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable);
    }
}
