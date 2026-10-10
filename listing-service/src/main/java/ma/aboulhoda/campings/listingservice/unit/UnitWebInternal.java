package ma.aboulhoda.campings.listingservice.unit;

import ma.aboulhoda.campings.common.client.listingservice.unit.dto.response.UnitInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.listingservice.unit.converter.UnitConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/units")
@RequiredArgsConstructor
public class UnitWebInternal {
    private final UnitService unitService;
    private final UnitConverter unitConverter;

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public Result<UnitInternalDto> findById(@PathVariable String id) {
        return Result.success(unitConverter.toInternal(unitService.findById(id)));
    }
}
