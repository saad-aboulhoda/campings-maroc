package ma.aboulhoda.campings.messagingservice.conversation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ConversationService {
    /** Returns the conversation of a reservation, opening it on first use. Camper and host only. */
    Conversation openForReservation(String reservationId);

    Page<Conversation> findMine(Pageable pageable);

    /** Loads a conversation and checks that the caller takes part in it. */
    Conversation findForParticipant(String id);
}
