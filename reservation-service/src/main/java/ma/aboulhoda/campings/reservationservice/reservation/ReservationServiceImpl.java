package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.common.client.listingservice.unit.UnitClientService;
import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.common.event.reservation.ReservationEvent;
import ma.aboulhoda.campings.common.event.reservation.ReservationEventType;
import ma.aboulhoda.campings.common.outbox.OutboxEventService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.reservationservice.inventory.InventoryService;
import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class ReservationServiceImpl implements ReservationService {
    static final int MAX_NIGHTS = 30;
    static final int MAX_DAYS_AHEAD = 365;

    private final ReservationRepo repo;
    private final InventoryService inventoryService;
    private final UnitClientService unitClient;
    private final OutboxEventService outboxEventService;
    private final TransactionTemplate transactionTemplate;
    private final Clock clock;
    private final long holdMinutes;

    public ReservationServiceImpl(ReservationRepo repo,
                                  InventoryService inventoryService,
                                  UnitClientService unitClient,
                                  OutboxEventService outboxEventService,
                                  PlatformTransactionManager transactionManager,
                                  Clock clock,
                                  @Value("${reservation.hold-minutes:15}") long holdMinutes) {
        this.repo = repo;
        this.inventoryService = inventoryService;
        this.unitClient = unitClient;
        this.outboxEventService = outboxEventService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.clock = clock;
        this.holdMinutes = holdMinutes;
    }

    @Override
    public Reservation create(Reservation item) {
        String camperId = UserContextHolder.userId();
        validateStay(item.getCheckIn(), item.getCheckOut());

        // Remote call first, so no database transaction stays open while waiting on the network.
        UnitInternalDto unit = unitClient.findById(item.getUnitId());
        if (!unit.isBookable()) {
            throw new InvalidArgumentsException("This unit is not open for booking.");
        }
        if (unit.getHostId().equals(camperId)) {
            throw new InvalidArgumentsException("You cannot book a unit on your own campsite.");
        }
        if (item.getGuests() > unit.getCapacity()) {
            throw new InvalidArgumentsException("This unit sleeps at most " + unit.getCapacity() + " guests.");
        }

        item.setId(null);
        item.setCamperId(camperId);
        item.setHostId(unit.getHostId());
        item.setUnitName(unit.getName());
        item.setCampsiteId(unit.getCampsiteId());
        item.setCampsiteName(unit.getCampsiteName());
        item.setNightlyPrice(unit.getNightlyPrice());
        item.setTotalPrice(unit.getNightlyPrice().multiply(BigDecimal.valueOf(item.getNights())));
        item.setStatus(ReservationStatus.PENDING_PAYMENT);
        item.setExpiresAt(LocalDateTime.now(clock).plusMinutes(holdMinutes));

        return transactionTemplate.execute(status -> {
            Reservation saved = repo.save(item);
            inventoryService.hold(saved.getId(), saved.getUnitId(), saved.getCheckIn(), saved.getCheckOut());
            return saved;
        });
    }

    @Override
    public Reservation findForParticipant(String id) {
        Reservation reservation = findById(id);
        if (!reservation.involves(UserContextHolder.userId()) && !UserContextHolder.isAdmin()) {
            throw new ResourceNotFoundException("The reservation was not found.");
        }
        return reservation;
    }

    @Override
    public Page<Reservation> findMine(Pageable pageable) {
        return repo.findByCamperId(UserContextHolder.userId(), pageable);
    }

    @Override
    public Page<Reservation> findForHost(Pageable pageable) {
        return repo.findByHostId(UserContextHolder.userId(), pageable);
    }

    @Override
    @Transactional
    public Reservation cancel(String id) {
        Reservation reservation = findById(id);
        if (!reservation.getCamperId().equals(UserContextHolder.userId())) {
            throw new ForbiddenRequestException("You do not have permission to cancel this reservation.");
        }
        if (!reservation.getStatus().holdsNights()) {
            throw new InvalidArgumentsException("This reservation is already " + reservation.getStatus().name().toLowerCase() + ".");
        }
        if (!LocalDate.now(clock).isBefore(reservation.getCheckIn())) {
            throw new InvalidArgumentsException("A reservation can only be cancelled before the check-in day.");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        inventoryService.release(reservation.getId());
        Reservation saved = repo.save(reservation);
        publish(saved, ReservationEventType.RESERVATION_CANCELLED);
        return saved;
    }

    @Override
    @Transactional
    public void confirmPayment(String reservationId, String paymentId) {
        Reservation reservation = findById(reservationId);
        switch (reservation.getStatus()) {
            case PENDING_PAYMENT -> {
                reservation.setStatus(ReservationStatus.CONFIRMED);
                reservation.setPaymentId(paymentId);
                reservation.setExpiresAt(null);
                publish(repo.save(reservation), ReservationEventType.RESERVATION_CONFIRMED);
            }
            case CONFIRMED -> {
                if (!paymentId.equals(reservation.getPaymentId())) {
                    log.warn("Reservation {} is already paid by {}, refunding duplicate payment {}",
                            reservationId, reservation.getPaymentId(), paymentId);
                    publish(reservation, ReservationEventType.RESERVATION_CANCELLED);
                }
            }
            case CANCELLED, EXPIRED -> {
                // The money arrived after the hold ended: the nights may be gone, so ask for a refund.
                log.warn("Payment {} arrived for {} reservation {}, requesting a refund",
                        paymentId, reservation.getStatus(), reservationId);
                publish(reservation, ReservationEventType.RESERVATION_CANCELLED);
            }
        }
    }

    @Override
    @Transactional
    public int expireOverdue() {
        List<Reservation> overdue = repo.findTop100ByStatusAndExpiresAtBefore(
                ReservationStatus.PENDING_PAYMENT, LocalDateTime.now(clock));
        for (Reservation reservation : overdue) {
            reservation.setStatus(ReservationStatus.EXPIRED);
            inventoryService.release(reservation.getId());
            publish(repo.save(reservation), ReservationEventType.RESERVATION_EXPIRED);
        }
        return overdue.size();
    }

    @Override
    public Reservation findById(String id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("The reservation was not found."));
    }

    private void publish(Reservation reservation, ReservationEventType type) {
        outboxEventService.saveEvent(ReservationEvent.builder()
                .reservationId(reservation.getId())
                .camperId(reservation.getCamperId())
                .hostId(reservation.getHostId())
                .totalPrice(reservation.getTotalPrice())
                .eventType(type)
                .build());
    }

    private void validateStay(LocalDate checkIn, LocalDate checkOut) {
        LocalDate today = LocalDate.now(clock);
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidArgumentsException("The check-out date must be after the check-in date.");
        }
        if (checkIn.isBefore(today)) {
            throw new InvalidArgumentsException("The check-in date cannot be in the past.");
        }
        if (checkIn.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            throw new InvalidArgumentsException("Bookings open at most " + MAX_DAYS_AHEAD + " days ahead.");
        }
        if (checkIn.plusDays(MAX_NIGHTS).isBefore(checkOut)) {
            throw new InvalidArgumentsException("A stay cannot be longer than " + MAX_NIGHTS + " nights.");
        }
    }
}
