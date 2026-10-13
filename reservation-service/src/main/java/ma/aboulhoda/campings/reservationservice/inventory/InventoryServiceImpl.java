package ma.aboulhoda.campings.reservationservice.inventory;

import ma.aboulhoda.campings.common.system.exception.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    static final String UNAVAILABLE = "This unit is not available for the selected dates.";

    private final NightLockRepo repo;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void hold(String reservationId, String unitId, LocalDate checkIn, LocalDate checkOut) {
        List<LocalDate> nights = checkIn.datesUntil(checkOut).toList();

        // Fast path with a clear error. The unique key below is what actually guarantees correctness
        // when two requests race for the same nights.
        if (repo.existsByUnitIdAndNightIn(unitId, nights)) {
            throw new ConflictException(UNAVAILABLE);
        }
        List<NightLock> locks = nights.stream()
                .map(night -> NightLock.builder().unitId(unitId).night(night).reservationId(reservationId).build())
                .toList();
        try {
            repo.saveAllAndFlush(locks);
        } catch (DataIntegrityViolationException | ConcurrencyFailureException e) {
            throw new ConflictException(UNAVAILABLE);
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void release(String reservationId) {
        repo.deleteByReservationId(reservationId);
    }

    @Override
    @Transactional(readOnly = true)
    public Set<String> findBookedUnitIds(Collection<String> unitIds, LocalDate checkIn, LocalDate checkOut) {
        if (unitIds.isEmpty()) {
            return Set.of();
        }
        return repo.findBookedUnitIds(unitIds, checkIn, checkOut);
    }
}
