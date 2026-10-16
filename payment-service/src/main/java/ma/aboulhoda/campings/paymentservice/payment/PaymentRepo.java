package ma.aboulhoda.campings.paymentservice.payment;

import ma.aboulhoda.campings.paymentservice.payment.util.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepo extends JpaRepository<Payment, String> {
    Optional<Payment> findByPayerIdAndIdempotencyKey(String payerId, String idempotencyKey);

    boolean existsByReservationIdAndStatus(String reservationId, PaymentStatus status);

    List<Payment> findByReservationIdAndStatus(String reservationId, PaymentStatus status);

    List<Payment> findByReservationIdAndPayerIdOrderByCreatedAtDesc(String reservationId, String payerId);
}
