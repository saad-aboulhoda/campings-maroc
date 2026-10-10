package ma.aboulhoda.campings.listingservice.campsite;

import ma.aboulhoda.campings.common.system.config.UserContextHolder;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.listingservice.campsite.converter.CampsiteConverter;
import ma.aboulhoda.campings.listingservice.campsite.dto.request.CampsiteCreateRequestDto;
import ma.aboulhoda.campings.listingservice.campsite.dto.request.CampsiteUpdateRequestDto;
import ma.aboulhoda.campings.listingservice.campsite.dto.response.CampsiteDto;
import ma.aboulhoda.campings.listingservice.campsite.util.Amenity;
import ma.aboulhoda.campings.listingservice.campsite.util.Region;
import ma.aboulhoda.campings.listingservice.unit.UnitService;
import ma.aboulhoda.campings.listingservice.unit.converter.UnitConverter;
import ma.aboulhoda.campings.listingservice.unit.dto.request.UnitCreateRequestDto;
import ma.aboulhoda.campings.listingservice.unit.dto.response.UnitDto;
import ma.aboulhoda.campings.listingservice.unit.util.UnitType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/v1/campsites")
@RequiredArgsConstructor
public class CampsiteWeb {
    private final CampsiteService campsiteService;
    private final CampsiteConverter campsiteConverter;
    private final UnitService unitService;
    private final UnitConverter unitConverter;

    @GetMapping
    @Transactional(readOnly = true)
    public Result<Page<CampsiteDto>> search(@RequestParam(required = false) Region region,
                                            @RequestParam(required = false) String city,
                                            @RequestParam(required = false) UnitType type,
                                            @RequestParam(required = false) @Min(1) @Max(20) Integer guests,
                                            @RequestParam(required = false) Amenity amenity,
                                            @PageableDefault(size = 20) Pageable pageable) {
        var criteria = new CampsiteSearchCriteria(region, city, type, guests, amenity);
        return Result.success(campsiteService.search(criteria, pageable).map(campsiteConverter::convert));
    }

    @GetMapping("/mine")
    @Transactional(readOnly = true)
    public Result<Page<CampsiteDto>> mine(@PageableDefault(size = 20) Pageable pageable) {
        return Result.success(campsiteService.findMine(pageable).map(campsiteConverter::convertForHost));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public Result<CampsiteDto> findById(@PathVariable String id) {
        Campsite campsite = campsiteService.findVisibleById(id);
        boolean isHost = UserContextHolder.isAuthenticated() && campsite.isOwnedBy(UserContextHolder.userId());
        return Result.success(isHost ? campsiteConverter.convertForHost(campsite) : campsiteConverter.convert(campsite));
    }

    @GetMapping("/{id}/availability")
    @Transactional(readOnly = true)
    public Result<List<UnitDto>> availability(@PathVariable String id,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                                              @RequestParam(required = false) @Min(1) @Max(20) Integer guests) {
        var availability = campsiteService.availability(id, checkIn, checkOut, guests);
        return Result.success(availability.entrySet().stream()
                .map(entry -> unitConverter.convert(entry.getKey(), entry.getValue()))
                .toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<CampsiteDto> create(@Valid @RequestBody CampsiteCreateRequestDto dto) {
        return Result.created(campsiteConverter.convertForHost(campsiteService.create(campsiteConverter.convert(dto))));
    }

    @PutMapping("/{id}")
    @Transactional
    public Result<CampsiteDto> update(@PathVariable String id, @Valid @RequestBody CampsiteUpdateRequestDto dto) {
        return Result.success(campsiteConverter.convertForHost(campsiteService.update(id, campsiteConverter.convert(dto))));
    }

    @PatchMapping("/{id}/publish")
    @Transactional
    public Result<CampsiteDto> publish(@PathVariable String id) {
        return Result.success(campsiteConverter.convertForHost(campsiteService.publish(id)));
    }

    @PatchMapping("/{id}/archive")
    @Transactional
    public Result<CampsiteDto> archive(@PathVariable String id) {
        return Result.success(campsiteConverter.convertForHost(campsiteService.archive(id)));
    }

    @PostMapping("/{id}/units")
    @ResponseStatus(HttpStatus.CREATED)
    public Result<UnitDto> addUnit(@PathVariable String id, @Valid @RequestBody UnitCreateRequestDto dto) {
        return Result.created(unitConverter.convert(unitService.create(id, unitConverter.convert(dto))));
    }
}
