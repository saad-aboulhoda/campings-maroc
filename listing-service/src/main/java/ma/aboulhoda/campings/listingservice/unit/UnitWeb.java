package ma.aboulhoda.campings.listingservice.unit;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.listingservice.unit.converter.UnitConverter;
import ma.aboulhoda.campings.listingservice.unit.dto.request.UnitUpdateRequestDto;
import ma.aboulhoda.campings.listingservice.unit.dto.response.UnitDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/units")
@RequiredArgsConstructor
public class UnitWeb {
    private final UnitService unitService;
    private final UnitConverter unitConverter;

    @PutMapping("/{id}")
    public Result<UnitDto> update(@PathVariable String id, @Valid @RequestBody UnitUpdateRequestDto dto) {
        return Result.success(unitConverter.convert(unitService.update(id, unitConverter.convert(dto))));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deactivate(@PathVariable String id) {
        unitService.deactivate(id);
        return Result.success();
    }
}
