package ma.aboulhoda.campings.reservationservice.reservation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryTask {
    private final ReservationService reservationService;

    @Scheduled(fixedDelayString = "${reservation.expiry.fixed-delay:60000}")
    public void expireOverdueReservations() {
        try {
            int expired = reservationService.expireOverdue();
            if (expired > 0) {
                log.info("Expired {} unpaid reservations", expired);
            }
        } catch (OptimisticLockingFailureException e) {
            // A payment confirmed one of them at the same moment; the next run picks up the rest.
            log.info("A reservation changed while expiring, retrying on the next run");
        }
    }
}
