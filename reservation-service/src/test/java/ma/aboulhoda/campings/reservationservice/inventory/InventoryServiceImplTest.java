package ma.aboulhoda.campings.reservationservice.inventory;

import ma.aboulhoda.campings.common.system.exception.ConflictException;
import ma.aboulhoda.campings.reservationservice.reservation.Reservation;
import ma.aboulhoda.campings.reservationservice.reservation.ReservationRepo;
import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs against the real schema (Flyway on H2) so the unique key on (unit_id, night) is exercised.
 * Each step commits on its own, like separate requests would.
 */
@DataJpaTest
@Import(InventoryServiceImpl.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class InventoryServiceImplTest {
    private static final LocalDate JULY_1 = LocalDate.of(2027, 7, 1);

    @Autowired
    private InventoryService inventoryService;
    @Autowired
    private NightLockRepo nightLockRepo;
    @Autowired
    private ReservationRepo reservationRepo;
    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate tx;

    @BeforeEach
    void setUp() {
        tx = new TransactionTemplate(transactionManager);
    }

    @AfterEach
    void cleanUp() {
        nightLockRepo.deleteAll();
        reservationRepo.deleteAll();
    }

    private String newReservation() {
        return reservationRepo.save(Reservation.builder()
                .camperId("camper").hostId("host").unitId("u-1").campsiteId("c-1")
                .checkIn(JULY_1).checkOut(JULY_1.plusDays(1)).guests(2)
                .nightlyPrice(BigDecimal.TEN).totalPrice(BigDecimal.TEN)
                .status(ReservationStatus.PENDING_PAYMENT)
                .build()).getId();
    }

    private void hold(String reservationId, String unitId, LocalDate checkIn, LocalDate checkOut) {
        tx.executeWithoutResult(status -> inventoryService.hold(reservationId, unitId, checkIn, checkOut));
    }

    @Test
    void holdTakesOneLockPerNightExcludingCheckOut() {
        String reservationId = newReservation();

        hold(reservationId, "u-1", JULY_1, JULY_1.plusDays(3));

        assertThat(nightLockRepo.countByReservationId(reservationId)).isEqualTo(3);
    }

    @Test
    void overlappingStaysOnTheSameUnitAreRejected() {
        hold(newReservation(), "u-1", JULY_1, JULY_1.plusDays(3));
        String second = newReservation();

        assertThatThrownBy(() -> hold(second, "u-1", JULY_1.plusDays(2), JULY_1.plusDays(5)))
                .isInstanceOf(ConflictException.class);
        assertThat(nightLockRepo.countByReservationId(second)).isZero();
    }

    @Test
    void backToBackStaysAndOtherUnitsAreAllowed() {
        hold(newReservation(), "u-1", JULY_1, JULY_1.plusDays(3));

        hold(newReservation(), "u-1", JULY_1.plusDays(3), JULY_1.plusDays(5));
        hold(newReservation(), "u-2", JULY_1, JULY_1.plusDays(3));

        assertThat(nightLockRepo.count()).isEqualTo(8);
    }

    @Test
    void releaseFreesTheNights() {
        String first = newReservation();
        hold(first, "u-1", JULY_1, JULY_1.plusDays(3));

        tx.executeWithoutResult(status -> inventoryService.release(first));
        hold(newReservation(), "u-1", JULY_1, JULY_1.plusDays(3));

        assertThat(nightLockRepo.countByReservationId(first)).isZero();
    }

    @Test
    void bookedUnitsAreTheOnesWithANightInsideTheStay() {
        hold(newReservation(), "u-1", JULY_1, JULY_1.plusDays(2));
        hold(newReservation(), "u-2", JULY_1.plusDays(5), JULY_1.plusDays(6));

        Set<String> booked = inventoryService.findBookedUnitIds(List.of("u-1", "u-2", "u-3"), JULY_1.plusDays(1), JULY_1.plusDays(5));

        assertThat(booked).containsExactly("u-1");
    }

    @Test
    void concurrentRequestsForTheSameNightsBookTheUnitOnlyOnce() throws Exception {
        int attempts = 8;
        List<String> reservationIds = IntStream.range(0, attempts).mapToObj(i -> newReservation()).toList();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(attempts);
        try {
            List<Future<Boolean>> futures = reservationIds.stream()
                    .map(id -> pool.submit(() -> {
                        start.await();
                        try {
                            hold(id, "u-1", JULY_1, JULY_1.plusDays(4));
                            return true;
                        } catch (ConflictException e) {
                            return false;
                        }
                    }))
                    .toList();
            start.countDown();

            long successes = 0;
            for (Future<Boolean> future : futures) {
                if (future.get(30, TimeUnit.SECONDS)) {
                    successes++;
                }
            }
            assertThat(successes).isEqualTo(1);
            assertThat(nightLockRepo.count()).isEqualTo(4);
        } finally {
            pool.shutdownNow();
        }
    }
}
