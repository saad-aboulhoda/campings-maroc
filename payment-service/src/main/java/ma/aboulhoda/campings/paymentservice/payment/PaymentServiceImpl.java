package ma.aboulhoda.campings.paymentservice.payment;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.event.payment.PaymentEvent;
import ma.aboulhoda.campings.common.event.payment.PaymentEventType;
import ma.aboulhoda.campings.common.outbox.OutboxEventService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.paymentservice.gateway.PaymentGateway;
import ma.aboulhoda.campings.paymentservice.gateway.PaymentGatewayResult;
import ma.aboulhoda.campings.paymentservice.payment.util.PaymentMethod;
import ma.aboulhoda.campings.paymentservice.payment.util.PaymentStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {
    static final String CURRENCY = "MAD";

    private final PaymentRepo repo;
    private final ReservationClientService reservationClient;
    private final PaymentGateway paymentGateway;
    private final OutboxEventService outboxEventService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public PaymentServiceImpl(PaymentRepo repo,
                              ReservationClientService reservationClient,
                              PaymentGateway paymentGateway,
                              OutboxEventService outboxEventService,
                              PlatformTransactionManager transactionManager,
                              Clock clock) {
        this.repo = repo;
        this.reservationClient = reservationClient;
        this.paymentGateway = paymentGateway;
        this.outboxEventService = outboxEventService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.clock = clock;
    }

    @Override
    public Payment pay(String reservationId, PaymentMethod method, String paymentToken, String idempotencyKey) {
        String payerId = UserContextHolder.userId();
        Optional<Payment> replay = repo.findByPayerIdAndIdempotencyKey(payerId, idempotencyKey);
        if (replay.isPresent()) {
            return checkReplay(replay.get(), reservationId);
        }

        ReservationInternalDto reservation = reservationClient.findById(reservationId);
        if (!payerId.equals(reservation.getCamperId())) {
            throw new ForbiddenRequestException("You can only pay for your own reservations.");
        }
        if (!"PENDING_PAYMENT".equals(reservation.getStatus())) {
            throw new InvalidArgumentsException("This reservation is not awaiting payment.");
        }
        if (reservation.getExpiresAt() != null && reservation.getExpiresAt().isBefore(LocalDateTime.now(clock))) {
            throw new InvalidArgumentsException("The payment deadline for this reservation has passed.");
        }
        if (repo.existsByReservationIdAndStatus(reservationId, PaymentStatus.SUCCEEDED)) {
            throw new ConflictException("This reservation is already paid.");
        }

        // The amount always comes from the reservation, never from the client.
        PaymentGatewayResult result = paymentGateway.charge(reservation.getTotalPrice(), CURRENCY, paymentToken, idempotencyKey);

        Payment payment = Payment.builder()
                .reservationId(reservationId)
                .payerId(payerId)
                .amount(reservation.getTotalPrice())
                .currency(CURRENCY)
                .method(method)
                .status(result.success() ? PaymentStatus.SUCCEEDED : PaymentStatus.FAILED)
                .providerReference(result.providerReference())
                .failureReason(result.failureReason())
                .idempotencyKey(idempotencyKey)
                .build();
        try {
            return transactionTemplate.execute(status -> {
                Payment saved = repo.saveAndFlush(payment);
                publish(saved, result.success() ? PaymentEventType.PAYMENT_SUCCEEDED : PaymentEventType.PAYMENT_FAILED);
                return saved;
            });
        } catch (DataIntegrityViolationException e) {
            // A concurrent request with the same key won the race; return its result.
            return repo.findByPayerIdAndIdempotencyKey(payerId, idempotencyKey)
                    .map(existing -> checkReplay(existing, reservationId))
                    .orElseThrow(() -> e);
        }
    }

    @Override
    public Payment findMine(String id) {
        return repo.findById(id)
                .filter(payment -> payment.getPayerId().equals(UserContextHolder.userId()))
                .orElseThrow(() -> new ResourceNotFoundException("The payment was not found."));
    }

    @Override
    public List<Payment> findMineForReservation(String reservationId) {
        return repo.findByReservationIdAndPayerIdOrderByCreatedAtDesc(reservationId, UserContextHolder.userId());
    }

    @Override
    @Transactional
    public int refundReservation(String reservationId) {
        List<Payment> payments = repo.findByReservationIdAndStatus(reservationId, PaymentStatus.SUCCEEDED);
        for (Payment payment : payments) {
            paymentGateway.refund(payment.getProviderReference(), payment.getAmount());
            payment.setStatus(PaymentStatus.REFUNDED);
            publish(repo.save(payment), PaymentEventType.PAYMENT_REFUNDED);
            log.info("Refunded payment {} of reservation {}", payment.getId(), reservationId);
        }
        return payments.size();
    }

    private Payment checkReplay(Payment payment, String reservationId) {
        if (!payment.getReservationId().equals(reservationId)) {
            throw new ConflictException("This idempotency key was already used for another reservation.");
        }
        return payment;
    }

    private void publish(Payment payment, PaymentEventType type) {
        outboxEventService.saveEvent(PaymentEvent.builder()
                .paymentId(payment.getId())
                .reservationId(payment.getReservationId())
                .userId(payment.getPayerId())
                .amount(payment.getAmount())
                .eventType(type)
                .build());
    }
}
