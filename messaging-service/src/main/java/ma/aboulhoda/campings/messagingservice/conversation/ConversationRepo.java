package ma.aboulhoda.campings.messagingservice.conversation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ConversationRepo extends JpaRepository<Conversation, String> {
    Optional<Conversation> findByReservationId(String reservationId);

    @Query("""
            select c from Conversation c
            where c.camperId = :userId or c.hostId = :userId
            order by coalesce(c.lastMessageAt, c.createdAt) desc
            """)
    Page<Conversation> findForParticipant(String userId, Pageable pageable);
}
