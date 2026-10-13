package ma.aboulhoda.campings.reservationservice.reservation.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ReservationCreateRequestDto {
    @NotBlank(message = "The unit id is required")
    private String unitId;
    @NotNull(message = "The check-in date is required")
    private LocalDate checkIn;
    @NotNull(message = "The check-out date is required")
    private LocalDate checkOut;
    @Min(value = 1, message = "At least one guest is required")
    @Max(value = 20, message = "At most 20 guests per reservation")
    private int guests;
}
