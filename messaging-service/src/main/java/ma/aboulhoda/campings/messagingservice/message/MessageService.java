package ma.aboulhoda.campings.messagingservice.message;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MessageService {
    Message send(String conversationId, String content);

    /** Newest first. */
    Page<Message> findByConversation(String conversationId, Pageable pageable);
}
