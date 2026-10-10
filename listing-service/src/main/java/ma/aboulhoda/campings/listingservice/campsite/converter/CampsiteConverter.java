package ma.aboulhoda.campings.listingservice.campsite.converter;

import ma.aboulhoda.campings.listingservice.campsite.Campsite;
import ma.aboulhoda.campings.listingservice.campsite.dto.request.CampsiteCreateRequestDto;
import ma.aboulhoda.campings.listingservice.campsite.dto.request.CampsiteUpdateRequestDto;
import ma.aboulhoda.campings.listingservice.campsite.dto.response.CampsiteDto;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import ma.aboulhoda.campings.listingservice.unit.converter.UnitConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class CampsiteConverter {
    private final UnitConverter unitConverter;

    public Campsite convert(CampsiteCreateRequestDto dto) {
        Campsite campsite = new Campsite();
        BeanUtils.copyProperties(dto, campsite, "amenities");
        campsite.setAmenities(new HashSet<>(Objects.requireNonNullElse(dto.getAmenities(), new HashSet<>())));
        return campsite;
    }

    public Campsite convert(CampsiteUpdateRequestDto dto) {
        Campsite campsite = new Campsite();
        BeanUtils.copyProperties(dto, campsite, "amenities");
        campsite.setAmenities(new HashSet<>(Objects.requireNonNullElse(dto.getAmenities(), new HashSet<>())));
        return campsite;
    }

    /** Converts with active units only, as shown to campers. */
    public CampsiteDto convert(Campsite campsite) {
        return convert(campsite, campsite.getUnits().stream().filter(Unit::isActive).toList());
    }

    /** Converts with every unit, as shown to the host. */
    public CampsiteDto convertForHost(Campsite campsite) {
        return convert(campsite, campsite.getUnits());
    }

    private CampsiteDto convert(Campsite campsite, List<Unit> units) {
        CampsiteDto dto = new CampsiteDto();
        BeanUtils.copyProperties(campsite, dto, "units", "amenities");
        dto.setAmenities(new HashSet<>(campsite.getAmenities()));
        dto.setUnits(units.stream().map(unitConverter::convert).toList());
        dto.setPriceFrom(campsite.getUnits().stream()
                .filter(Unit::isActive)
                .map(Unit::getNightlyPrice)
                .min(BigDecimal::compareTo)
                .orElse(null));
        return dto;
    }
}
