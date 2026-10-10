package ma.aboulhoda.campings.common.client.reservationservice.reservation.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationInternalDto {
    private String id;
    private String camperId;
    private String hostId;
    private String unitId;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private BigDecimal totalPrice;
    private String status;
    /** Payment deadline while the reservation is pending. */
    private LocalDateTime expiresAt;
}
