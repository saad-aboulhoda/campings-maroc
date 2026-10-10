package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.listingservice.unit.Unit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface CampsiteService {
    Page<Campsite> search(CampsiteSearchCriteria criteria, Pageable pageable);

    /** Published campsites are visible to everyone, other states only to their host. */
    Campsite findVisibleById(String id);

    Page<Campsite> findMine(Pageable pageable);

    Campsite create(Campsite item);

    Campsite update(String id, Campsite item);

    Campsite publish(String id);

    Campsite archive(String id);

    /** Active units of a published campsite, each mapped to whether it is free for the whole stay. */
    Map<Unit, Boolean> availability(String id, LocalDate checkIn, LocalDate checkOut, Integer guests);

    /** Loads a campsite and checks that the caller is its host. */
    Campsite findOwned(String id);

    List<Unit> activeUnits(Campsite campsite);
}
