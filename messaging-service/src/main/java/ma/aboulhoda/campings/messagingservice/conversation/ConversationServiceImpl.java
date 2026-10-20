package ma.aboulhoda.campings.messagingservice.conversation;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {
    private final ConversationRepo repo;
    private final ReservationClientService reservationClient;

    @Override
    public Conversation openForReservation(String reservationId) {
        String userId = UserContextHolder.userId();
        var existing = repo.findByReservationId(reservationId);
        if (existing.isPresent()) {
            return checkParticipant(existing.get(), userId);
        }

        ReservationInternalDto reservation = reservationClient.findById(reservationId);
        if (!userId.equals(reservation.getCamperId()) && !userId.equals(reservation.getHostId())) {
            throw new ForbiddenRequestException("Only the camper and the host can talk about this reservation.");
        }
        try {
            return repo.saveAndFlush(Conversation.builder()
                    .reservationId(reservationId)
                    .camperId(reservation.getCamperId())
                    .hostId(reservation.getHostId())
                    .build());
        } catch (DataIntegrityViolationException e) {
            // The other participant opened it at the same moment.
            return repo.findByReservationId(reservationId).orElseThrow(() -> e);
        }
    }

    @Override
    public Page<Conversation> findMine(Pageable pageable) {
        return repo.findForParticipant(UserContextHolder.userId(), pageable);
    }

    @Override
    public Conversation findForParticipant(String id) {
        Conversation conversation = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("The conversation was not found."));
        return checkParticipant(conversation, UserContextHolder.userId());
    }

    private Conversation checkParticipant(Conversation conversation, String userId) {
        if (!conversation.hasParticipant(userId)) {
            throw new ResourceNotFoundException("The conversation was not found.");
        }
        return conversation;
    }
}
