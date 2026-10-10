package ma.aboulhoda.campings.listingservice.unit;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.exception.ForbiddenRequestException;
import ma.aboulhoda.campings.common.system.exception.ResourceNotFoundException;
import ma.aboulhoda.campings.listingservice.campsite.Campsite;
import ma.aboulhoda.campings.listingservice.campsite.CampsiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UnitServiceImpl implements UnitService {
    private final UnitRepo repo;
    private final CampsiteService campsiteService;

    @Override
    @Transactional
    public Unit create(String campsiteId, Unit item) {
        Campsite campsite = campsiteService.findOwned(campsiteId);
        item.setId(null);
        item.setCampsite(campsite);
        item.setActive(true);
        Unit saved = repo.save(item);
        campsite.getUnits().add(saved);
        return saved;
    }

    @Override
    @Transactional
    public Unit update(String id, Unit item) {
        Unit unit = findOwned(id);
        unit.setName(item.getName());
        unit.setType(item.getType());
        unit.setCapacity(item.getCapacity());
        unit.setNightlyPrice(item.getNightlyPrice());
        return repo.save(unit);
    }

    @Override
    @Transactional
    public void deactivate(String id) {
        Unit unit = findOwned(id);
        unit.setActive(false);
        repo.save(unit);
    }

    @Override
    public Unit findById(String id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("The unit was not found."));
    }

    private Unit findOwned(String id) {
        Unit unit = findById(id);
        if (!unit.getCampsite().isOwnedBy(UserContextHolder.userId())) {
            throw new ForbiddenRequestException("You do not have permission to manage this unit.");
        }
        return unit;
    }
}
