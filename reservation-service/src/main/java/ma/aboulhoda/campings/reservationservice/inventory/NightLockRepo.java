package ma.aboulhoda.campings.reservationservice.inventory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;

public interface NightLockRepo extends JpaRepository<NightLock, String> {

    boolean existsByUnitIdAndNightIn(String unitId, Collection<LocalDate> nights);

    long countByReservationId(String reservationId);

    @Query("""
            select distinct n.unitId from NightLock n
            where n.unitId in :unitIds and n.night >= :checkIn and n.night < :checkOut
            """)
    Set<String> findBookedUnitIds(Collection<String> unitIds, LocalDate checkIn, LocalDate checkOut);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from NightLock n where n.reservationId = :reservationId")
    int deleteByReservationId(String reservationId);
}
