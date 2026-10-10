package ma.aboulhoda.campings.listingservice.unit.converter;

import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.listingservice.unit.Unit;
import ma.aboulhoda.campings.listingservice.unit.dto.request.UnitCreateRequestDto;
import ma.aboulhoda.campings.listingservice.unit.dto.request.UnitUpdateRequestDto;
import ma.aboulhoda.campings.listingservice.unit.dto.response.UnitDto;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class UnitConverter {

    public Unit convert(UnitCreateRequestDto dto) {
        Unit unit = new Unit();
        BeanUtils.copyProperties(dto, unit);
        return unit;
    }

    public Unit convert(UnitUpdateRequestDto dto) {
        Unit unit = new Unit();
        BeanUtils.copyProperties(dto, unit);
        return unit;
    }

    public UnitDto convert(Unit unit) {
        UnitDto dto = new UnitDto();
        BeanUtils.copyProperties(unit, dto);
        dto.setCampsiteId(unit.getCampsite().getId());
        return dto;
    }

    public UnitDto convert(Unit unit, boolean available) {
        UnitDto dto = convert(unit);
        dto.setAvailable(available);
        return dto;
    }

    public UnitInternalDto toInternal(Unit unit) {
        UnitInternalDto dto = new UnitInternalDto();
        dto.setId(unit.getId());
        dto.setName(unit.getName());
        dto.setCampsiteId(unit.getCampsite().getId());
        dto.setCampsiteName(unit.getCampsite().getName());
        dto.setHostId(unit.getCampsite().getHostId());
        dto.setCapacity(unit.getCapacity());
        dto.setNightlyPrice(unit.getNightlyPrice());
        dto.setBookable(unit.isBookable());
        return dto;
    }
}
