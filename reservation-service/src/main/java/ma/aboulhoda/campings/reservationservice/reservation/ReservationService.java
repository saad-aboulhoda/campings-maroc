package ma.aboulhoda.campings.reservationservice.reservation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReservationService {
    /** Creates a reservation that holds its nights until the payment deadline. */
    Reservation create(Reservation item);

    Reservation findForParticipant(String id);

    Page<Reservation> findMine(Pageable pageable);

    Page<Reservation> findForHost(Pageable pageable);

    Reservation cancel(String id);

    /** Applies a successful payment. Safe to call more than once for the same payment. */
    void confirmPayment(String reservationId, String paymentId);

    /** Expires unpaid reservations whose deadline has passed and releases their nights. */
    int expireOverdue();

    Reservation findById(String id);
}
