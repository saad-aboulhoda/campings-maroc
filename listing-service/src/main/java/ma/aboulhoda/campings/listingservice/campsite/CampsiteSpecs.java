package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.CampsiteStatus;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

public final class CampsiteSpecs {

    private CampsiteSpecs() {
    }

    public static Specification<Campsite> hasStatus(CampsiteStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Campsite> inRegion(Region region) {
        return (root, query, cb) -> cb.equal(root.get("region"), region);
    }

    public static Specification<Campsite> cityContains(String city) {
        return (root, query, cb) -> cb.like(cb.lower(root.get("city")), "%" + city.trim().toLowerCase() + "%");
    }

    public static Specification<Campsite> hasAmenity(Amenity amenity) {
        return (root, query, cb) -> cb.isMember(amenity, root.get("amenities"));
    }

    /** Campsites with at least one active unit of the given type (optional) that fits the group. */
    public static Specification<Campsite> hasUnitFor(UnitType type, Integer guests) {
        return (root, query, cb) -> {
            Subquery<String> subquery = query.subquery(String.class);
            Root<Unit> unit = subquery.from(Unit.class);
            var predicate = cb.and(
                    cb.equal(unit.get("campsite"), root),
                    cb.isTrue(unit.get("active")));
            if (type != null) {
                predicate = cb.and(predicate, cb.equal(unit.get("type"), type));
            }
            if (guests != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(unit.get("capacity"), guests));
            }
            subquery.select(unit.get("id")).where(predicate);
            return cb.exists(subquery);
        };
    }
}
