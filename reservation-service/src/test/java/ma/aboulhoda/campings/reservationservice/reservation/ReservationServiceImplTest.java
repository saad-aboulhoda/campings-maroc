package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.common.client.listingservice.unit.UnitClientService;
import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.common.event.reservation.ReservationEvent;
import ma.aboulhoda.campings.common.event.reservation.ReservationEventType;
import ma.aboulhoda.campings.common.outbox.OutboxEventService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.config.UserInfo;
import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.reservationservice.inventory.InventoryService;
import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TODAY = LocalDate.now(CLOCK);

    @Mock
    private ReservationRepo repo;
    @Mock
    private InventoryService inventoryService;
    @Mock
    private UnitClientService unitClient;
    @Mock
    private OutboxEventService outboxEventService;
    @Mock
    private PlatformTransactionManager transactionManager;

    private ReservationServiceImpl reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationServiceImpl(repo, inventoryService, unitClient, outboxEventService,
                transactionManager, CLOCK, 15);
        UserContextHolder.setUserInfo(new UserInfo("camper-1", "camper@example.com", Set.of("ROLE_CAMPER")));
    }

    @AfterEach
    void clearContext() {
        UserContextHolder.clear();
    }

    private static UnitInternalDto unit(boolean bookable) {
        UnitInternalDto unit = new UnitInternalDto();
        unit.setId("u-1");
        unit.setName("Tent 1");
        unit.setCampsiteId("c-1");
        unit.setCampsiteName("Oasis Camp");
        unit.setHostId("host-1");
        unit.setCapacity(4);
        unit.setNightlyPrice(new BigDecimal("250.00"));
        unit.setBookable(bookable);
        return unit;
    }

    private static Reservation request(LocalDate checkIn, LocalDate checkOut, int guests) {
        return Reservation.builder().unitId("u-1").checkIn(checkIn).checkOut(checkOut).guests(guests).build();
    }

    private static Reservation existing(ReservationStatus status) {
        return Reservation.builder().id("r-1").camperId("camper-1").hostId("host-1").unitId("u-1")
                .checkIn(TODAY.plusDays(10)).checkOut(TODAY.plusDays(12)).guests(2)
                .totalPrice(new BigDecimal("500.00")).status(status).build();
    }

    @Test
    void createPricesTheStayAndHoldsEveryNight() {
        when(unitClient.findById("u-1")).thenReturn(unit(true));
        when(repo.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setId("r-new");
            return reservation;
        });

        Reservation created = reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(8), 3));

        assertThat(created.getCamperId()).isEqualTo("camper-1");
        assertThat(created.getHostId()).isEqualTo("host-1");
        assertThat(created.getTotalPrice()).isEqualByComparingTo("750.00");
        assertThat(created.getStatus()).isEqualTo(ReservationStatus.PENDING_PAYMENT);
        assertThat(created.getExpiresAt()).isEqualTo(LocalDateTime.now(CLOCK).plusMinutes(15));
        verify(inventoryService).hold("r-new", "u-1", TODAY.plusDays(5), TODAY.plusDays(8));
    }

    @Test
    void createFailsWhenTheNightsAreTaken() {
        when(unitClient.findById("u-1")).thenReturn(unit(true));
        when(repo.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));
        doThrow(new ConflictException("taken")).when(inventoryService).hold(any(), anyString(), any(), any());

        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(8), 2)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void createRejectsInvalidStaysWithoutCallingTheListingService() {
        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(5), 2)))
                .isInstanceOf(InvalidArgumentsException.class);
        assertThatThrownBy(() -> reservationService.create(request(TODAY.minusDays(1), TODAY.plusDays(2), 2)))
                .isInstanceOf(InvalidArgumentsException.class);
        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(1), TODAY.plusDays(40), 2)))
                .isInstanceOf(InvalidArgumentsException.class);
        verifyNoInteractions(unitClient);
    }

    @Test
    void createRejectsUnbookableUnitsAndTooManyGuests() {
        when(unitClient.findById("u-1")).thenReturn(unit(false), unit(true));

        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(6), 2)))
                .isInstanceOf(InvalidArgumentsException.class);
        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(6), 5)))
                .isInstanceOf(InvalidArgumentsException.class);
        verify(repo, never()).save(any());
    }

    @Test
    void hostsCannotBookTheirOwnUnits() {
        UserContextHolder.setUserInfo(new UserInfo("host-1", "host@example.com", Set.of("ROLE_HOST")));
        when(unitClient.findById("u-1")).thenReturn(unit(true));

        assertThatThrownBy(() -> reservationService.create(request(TODAY.plusDays(5), TODAY.plusDays(6), 2)))
                .isInstanceOf(InvalidArgumentsException.class);
    }

    @Test
    void cancelReleasesTheNightsAndPublishesAnEvent() {
        Reservation reservation = existing(ReservationStatus.CONFIRMED);
        when(repo.findById("r-1")).thenReturn(Optional.of(reservation));
        when(repo.save(reservation)).thenReturn(reservation);

        reservationService.cancel("r-1");

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        verify(inventoryService).release("r-1");
        ArgumentCaptor<ReservationEvent> event = ArgumentCaptor.forClass(ReservationEvent.class);
        verify(outboxEventService).saveEvent(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(ReservationEventType.RESERVATION_CANCELLED);
    }

    @Test
    void onlyTheCamperCanCancel() {
        UserContextHolder.setUserInfo(new UserInfo("someone", "someone@example.com", Set.of("ROLE_CAMPER")));
        when(repo.findById("r-1")).thenReturn(Optional.of(existing(ReservationStatus.CONFIRMED)));

        assertThatThrownBy(() -> reservationService.cancel("r-1")).isInstanceOf(ForbiddenRequestException.class);
    }

    @Test
    void paymentConfirmsAPendingReservationOnce() {
        Reservation reservation = existing(ReservationStatus.PENDING_PAYMENT);
        when(repo.findById("r-1")).thenReturn(Optional.of(reservation));
        when(repo.save(reservation)).thenReturn(reservation);

        reservationService.confirmPayment("r-1", "p-1");
        reservationService.confirmPayment("r-1", "p-1");

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservation.getPaymentId()).isEqualTo("p-1");
        assertThat(reservation.getExpiresAt()).isNull();
        verify(outboxEventService).saveEvent(any(ReservationEvent.class));
    }

    @Test
    void aLatePaymentForAnExpiredReservationIsRefunded() {
        when(repo.findById("r-1")).thenReturn(Optional.of(existing(ReservationStatus.EXPIRED)));

        reservationService.confirmPayment("r-1", "p-1");

        ArgumentCaptor<ReservationEvent> event = ArgumentCaptor.forClass(ReservationEvent.class);
        verify(outboxEventService).saveEvent(event.capture());
        assertThat(event.getValue().getEventType()).isEqualTo(ReservationEventType.RESERVATION_CANCELLED);
        verify(repo, never()).save(any());
    }

    @Test
    void expireOverdueReleasesUnpaidReservations() {
        Reservation overdue = existing(ReservationStatus.PENDING_PAYMENT);
        when(repo.findTop100ByStatusAndExpiresAtBefore(ReservationStatus.PENDING_PAYMENT, LocalDateTime.now(CLOCK)))
                .thenReturn(List.of(overdue));
        when(repo.save(overdue)).thenReturn(overdue);

        assertThat(reservationService.expireOverdue()).isEqualTo(1);
        assertThat(overdue.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
        verify(inventoryService).release("r-1");
    }
}
