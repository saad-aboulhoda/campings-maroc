package ma.aboulhoda.campings.paymentservice.payment;

import ma.aboulhoda.campings.paymentservice.payment.util.PaymentMethod;

import java.util.List;

public interface PaymentService {
    /**
     * Charges the amount due for a pending reservation. Repeating a request with the same
     * idempotency key returns the first payment instead of charging again.
     */
    Payment pay(String reservationId, PaymentMethod method, String paymentToken, String idempotencyKey);

    Payment findMine(String id);

    List<Payment> findMineForReservation(String reservationId);

    /** Refunds every successful payment of a cancelled or expired reservation. Safe to repeat. */
    int refundReservation(String reservationId);
}
