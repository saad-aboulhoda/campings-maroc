package ma.aboulhoda.campings.listingservice.unit;

public interface UnitService {
    Unit create(String campsiteId, Unit item);

    Unit update(String id, Unit item);

    /** Units are deactivated rather than deleted, so past reservations keep pointing at them. */
    void deactivate(String id);

    Unit findById(String id);
}
