package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepo extends JpaRepository<Reservation, String> {
    Page<Reservation> findByCamperId(String camperId, Pageable pageable);

    Page<Reservation> findByHostId(String hostId, Pageable pageable);

    List<Reservation> findTop100ByStatusAndExpiresAtBefore(ReservationStatus status, LocalDateTime now);
}
