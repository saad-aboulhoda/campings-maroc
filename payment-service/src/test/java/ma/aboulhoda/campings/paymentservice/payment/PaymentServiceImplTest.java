package ma.aboulhoda.campings.paymentservice.payment;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.event.payment.PaymentEvent;
import ma.aboulhoda.campings.common.event.payment.PaymentEventType;
import ma.aboulhoda.campings.common.outbox.OutboxEventService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.paymentservice.gateway.PaymentGateway;
import ma.aboulhoda.campings.paymentservice.gateway.PaymentGatewayResult;
import ma.aboulhoda.campings.paymentservice.payment.util.PaymentMethod;
import ma.aboulhoda.campings.paymentservice.payment.util.PaymentStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.PlatformTransactionManager;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private PaymentRepo repo;
    @Mock
    private ReservationClientService reservationClient;
    @Mock
    private PaymentGateway paymentGateway;
    @Mock
    private OutboxEventService outboxEventService;
    @Mock
    private PlatformTransactionManager transactionManager;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentServiceImpl(repo, reservationClient, paymentGateway, outboxEventService, transactionManager, CLOCK);
        UserContextHolder.setUserInfo(new UserInfo("camper-1", "camper@example.com", Set.of("ROLE_CAMPER")));
    }

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private static ReservationInternalDto reservation(String status) {
        ReservationInternalDto reservation = new ReservationInternalDto();
        reservation.setId("r-1");
        reservation.setCamperId("camper-1");
        reservation.setHostId("host-1");
        reservation.setTotalPrice(new BigDecimal("750.00"));
        reservation.setStatus(status);
        reservation.setExpiresAt(LocalDateTime.now(CLOCK).plusMinutes(10));
        return reservation;
    }

    @Test
    void payChargesTheReservationTotalAndPublishesSuccess() {
        when(repo.findByPayerIdAndIdempotencyKey("camper-1", "key-1")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation("PENDING_PAYMENT"));
        when(paymentGateway.charge(new BigDecimal("750.00"), "MAD", "tok_visa", "key-1"))
                .thenReturn(PaymentGatewayResult.succeeded("sim_1"));
        when(repo.saveAndFlush(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.pay("r-1", PaymentMethod.CARD, "tok_visa", "key-1");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(payment.getAmount()).isEqualByComparingTo("750.00");
        ArgumentCaptor<PaymentEvent> event = ArgumentCaptor.forClass(PaymentEvent.class);
        verify(outboxEventService).saveEvent(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(PaymentEventType.PAYMENT_SUCCEEDED);
    }

    @Test
    void aDeclinedChargeIsStoredAsFailed() {
        when(repo.findByPayerIdAndIdempotencyKey("camper-1", "key-2")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation("PENDING_PAYMENT"));
        when(paymentGateway.charge(any(), anyString(), anyString(), anyString()))
                .thenReturn(PaymentGatewayResult.failed("The card was declined."));
        when(repo.saveAndFlush(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment payment = paymentService.pay("r-1", PaymentMethod.CARD, "tok_declined", "key-2");

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.getFailureReason()).isEqualTo("The card was declined.");
    }

    @Test
    void retryingWithTheSameKeyReturnsTheFirstPaymentWithoutCharging() {
        Payment first = Payment.builder().id("p-1").reservationId("r-1").payerId("camper-1").status(PaymentStatus.SUCCEEDED).build();
        when(repo.findByPayerIdAndIdempotencyKey("camper-1", "key-1")).thenReturn(Optional.of(first));

        assertThat(paymentService.pay("r-1", PaymentMethod.CARD, "tok_visa", "key-1")).isSameAs(first);
        verifyNoInteractions(paymentGateway, reservationClient);
    }

    @Test
    void reusingAKeyForAnotherReservationIsAConflict() {
        Payment first = Payment.builder().id("p-1").reservationId("r-other").payerId("camper-1").build();
        when(repo.findByPayerIdAndIdempotencyKey("camper-1", "key-1")).thenReturn(Optional.of(first));

        assertThatThrownBy(() -> paymentService.pay("r-1", PaymentMethod.CARD, "tok_visa", "key-1"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void onlyTheCamperCanPay() {
        UserContextHolder.setUserInfo(new UserInfo("someone", "someone@example.com", Set.of("ROLE_CAMPER")));
        when(repo.findByPayerIdAndIdempotencyKey("someone", "key-1")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation("PENDING_PAYMENT"));

        assertThatThrownBy(() -> paymentService.pay("r-1", PaymentMethod.CARD, "tok_visa", "key-1"))
                .isInstanceOf(ForbiddenRequestException.class);
        verifyNoInteractions(paymentGateway);
    }

    @Test
    void reservationsThatAreNotPendingCannotBePaid() {
        when(repo.findByPayerIdAndIdempotencyKey("camper-1", "key-1")).thenReturn(Optional.empty());
        when(reservationClient.findById("r-1")).thenReturn(reservation("CANCELLED"));

        assertThatThrownBy(() -> paymentService.pay("r-1", PaymentMethod.CARD, "tok_visa", "key-1"))
                .isInstanceOf(InvalidArgumentsException.class);
        verifyNoInteractions(paymentGateway);
    }

    @Test
    void refundReservationRefundsEverySuccessfulPayment() {
        Payment payment = Payment.builder().id("p-1").reservationId("r-1").payerId("camper-1")
                .amount(new BigDecimal("750.00")).providerReference("sim_1").status(PaymentStatus.SUCCEEDED).build();
        when(repo.findByReservationIdAndStatus("r-1", PaymentStatus.SUCCEEDED)).thenReturn(List.of(payment));
        when(repo.save(payment)).thenReturn(payment);

        assertThat(paymentService.refundReservation("r-1")).isEqualTo(1);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        verify(paymentGateway).refund("sim_1", new BigDecimal("750.00"));
    }

    @Test
    void refundingTwiceDoesNothingTheSecondTime() {
        when(repo.findByReservationIdAndStatus("r-1", PaymentStatus.SUCCEEDED)).thenReturn(List.of());

        assertThat(paymentService.refundReservation("r-1")).isZero();
        verify(paymentGateway, never()).refund(anyString(), any());
    }
}
