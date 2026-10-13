package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response.ReservationInternalDto;
import ma.aboulhoda.campings.common.system.dto.response.Result;
import ma.aboulhoda.campings.reservationservice.inventory.InventoryService;
import ma.aboulhoda.campings.reservationservice.reservation.converter.ReservationConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/internal/reservations")
@RequiredArgsConstructor
public class ReservationWebInternal {
    private final ReservationService reservationService;
    private final InventoryService inventoryService;
    private final ReservationConverter reservationConverter;

    @GetMapping("/{id}")
    public Result<ReservationInternalDto> findById(@PathVariable String id) {
        return Result.success(reservationConverter.toInternal(reservationService.findById(id)));
    }

    /** Units with at least one held or confirmed night between check-in and check-out. */
    @GetMapping("/booked-units")
    public Result<Set<String>> findBookedUnitIds(@RequestParam List<String> unitIds,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return Result.success(inventoryService.findBookedUnitIds(unitIds, checkIn, checkOut));
    }
}
