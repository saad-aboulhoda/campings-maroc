package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.reservationservice.reservation.converter.ReservationConverter;
import ma.aboulhoda.campings.reservationservice.reservation.dto.request.ReservationCreateRequestDto;
import ma.aboulhoda.campings.reservationservice.reservation.dto.response.ReservationDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/reservations")
@RequiredArgsConstructor
public class ReservationWeb {
    private final ReservationService reservationService;
    private final ReservationConverter reservationConverter;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<ReservationDto> create(@Valid @RequestBody ReservationCreateRequestDto dto) {
        Reservation saved = reservationService.create(reservationConverter.convert(dto));
        return Result.created(reservationConverter.convert(saved));
    }

    @GetMapping
    public Result<Page<ReservationDto>> mine(@PageableDefault(size = 20, sort = "checkIn", direction = Sort.Direction.DESC) Pageable pageable) {
        return Result.success(reservationService.findMine(pageable).map(reservationConverter::convert));
    }

    @GetMapping("/host")
    public Result<Page<ReservationDto>> forHost(@PageableDefault(size = 20, sort = "checkIn") Pageable pageable) {
        return Result.success(reservationService.findForHost(pageable).map(reservationConverter::convert));
    }

    @GetMapping("/{id}")
    public Result<ReservationDto> findById(@PathVariable String id) {
        return Result.success(reservationConverter.convert(reservationService.findForParticipant(id)));
    }

    @PatchMapping("/{id}/cancel")
    public Result<ReservationDto> cancel(@PathVariable String id) {
        return Result.success(reservationConverter.convert(reservationService.cancel(id)));
    }
}
