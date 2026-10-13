package ma.aboulhoda.campings.reservationservice.inventory;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

public interface InventoryService {
    /**
     * Takes every night of the stay (check-in included, check-out excluded) for the reservation.
     *
     * @throws ma.aboulhoda.campings.common.system.exception.ConflictException if any night is already taken
     */
    void hold(String reservationId, String unitId, LocalDate checkIn, LocalDate checkOut);

    /** Frees the nights of a cancelled or expired reservation. */
    void release(String reservationId);

    Set<String> findBookedUnitIds(Collection<String> unitIds, LocalDate checkIn, LocalDate checkOut);
}
