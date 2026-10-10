package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.ReservationClientService;
import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.InvalidArgumentsException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.listingservice.campsite.util.CampsiteStatus;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CampsiteServiceImpl implements CampsiteService {
    static final int MAX_NIGHTS = 30;

    private final CampsiteRepo repo;
    private final ReservationClientService reservationClient;

    @Override
    public Page<Campsite> search(CampsiteSearchCriteria criteria, Pageable pageable) {
        Specification<Campsite> spec = CampsiteSpecs.hasStatus(CampsiteStatus.PUBLISHED);
        if (criteria.region() != null) {
            spec = spec.and(CampsiteSpecs.inRegion(criteria.region()));
        }
        if (StringUtils.hasText(criteria.city())) {
            spec = spec.and(CampsiteSpecs.cityContains(criteria.city()));
        }
        if (criteria.amenity() != null) {
            spec = spec.and(CampsiteSpecs.hasAmenity(criteria.amenity()));
        }
        if (criteria.type() != null || criteria.guests() != null) {
            spec = spec.and(CampsiteSpecs.hasUnitFor(criteria.type(), criteria.guests()));
        }
        return repo.findAll(spec, pageable);
    }

    @Override
    public Campsite findVisibleById(String id) {
        Campsite campsite = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("The campsite was not found."));
        if (campsite.isPublished()) {
            return campsite;
        }
        boolean isHost = UserContextHolder.isAuthenticated() && campsite.isOwnedBy(UserContextHolder.userId());
        if (!isHost && !UserContextHolder.isAdmin()) {
            throw new ResourceNotFoundException("The campsite was not found.");
        }
        return campsite;
    }

    @Override
    public Page<Campsite> findMine(Pageable pageable) {
        return repo.findByHostId(UserContextHolder.userId(), pageable);
    }

    @Override
    @Transactional
    public Campsite create(Campsite item) {
        item.setId(null);
        item.setHostId(UserContextHolder.userId());
        item.setStatus(CampsiteStatus.DRAFT);
        return repo.save(item);
    }

    @Override
    @Transactional
    public Campsite update(String id, Campsite item) {
        Campsite campsite = findOwned(id);
        campsite.setName(item.getName());
        campsite.setDescription(item.getDescription());
        campsite.setRegion(item.getRegion());
        campsite.setCity(item.getCity());
        campsite.setAddress(item.getAddress());
        campsite.setLatitude(item.getLatitude());
        campsite.setLongitude(item.getLongitude());
        campsite.getAmenities().clear();
        campsite.getAmenities().addAll(item.getAmenities());
        return repo.save(campsite);
    }

    @Override
    @Transactional
    public Campsite publish(String id) {
        Campsite campsite = findOwned(id);
        if (campsite.getStatus() == CampsiteStatus.ARCHIVED) {
            throw new InvalidArgumentsException("An archived campsite cannot be published again.");
        }
        if (activeUnits(campsite).isEmpty()) {
            throw new InvalidArgumentsException("Add at least one active unit before publishing the campsite.");
        }
        campsite.setStatus(CampsiteStatus.PUBLISHED);
        return repo.save(campsite);
    }

    @Override
    @Transactional
    public Campsite archive(String id) {
        Campsite campsite = findOwned(id);
        campsite.setStatus(CampsiteStatus.ARCHIVED);
        return repo.save(campsite);
    }

    @Override
    public Map<Unit, Boolean> availability(String id, LocalDate checkIn, LocalDate checkOut, Integer guests) {
        validateStay(checkIn, checkOut);
        Campsite campsite = repo.findById(id)
                .filter(Campsite::isPublished)
                .orElseThrow(() -> new ResourceNotFoundException("The campsite was not found."));

        List<Unit> units = activeUnits(campsite).stream()
                .filter(unit -> guests == null || unit.getCapacity() >= guests)
                .sorted(Comparator.comparing(Unit::getNightlyPrice))
                .toList();
        Set<String> booked = reservationClient.findBookedUnitIds(units.stream().map(Unit::getId).toList(), checkIn, checkOut);

        Map<Unit, Boolean> availability = new LinkedHashMap<>();
        units.forEach(unit -> availability.put(unit, !booked.contains(unit.getId())));
        return availability;
    }

    @Override
    public Campsite findOwned(String id) {
        Campsite campsite = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("The campsite was not found."));
        if (!campsite.isOwnedBy(UserContextHolder.userId())) {
            throw new ForbiddenRequestException("You do not have permission to manage this campsite.");
        }
        return campsite;
    }

    @Override
    public List<Unit> activeUnits(Campsite campsite) {
        return campsite.getUnits().stream().filter(Unit::isActive).toList();
    }

    static void validateStay(LocalDate checkIn, LocalDate checkOut) {
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidArgumentsException("The check-out date must be after the check-in date.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidArgumentsException("The check-in date cannot be in the past.");
        }
        if (checkIn.plusDays(MAX_NIGHTS).isBefore(checkOut)) {
            throw new InvalidArgumentsException("A stay cannot be longer than " + MAX_NIGHTS + " nights.");
        }
    }
}
