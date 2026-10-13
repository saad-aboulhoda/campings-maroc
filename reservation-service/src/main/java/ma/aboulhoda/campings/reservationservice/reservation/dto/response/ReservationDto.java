package ma.aboulhoda.campings.reservationservice.reservation.dto.response;

import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReservationDto {
    private String id;
    private String camperId;
    private String hostId;
    private String unitId;
    private String unitName;
    private String campsiteId;
    private String campsiteName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private long nights;
    private int guests;
    private BigDecimal nightlyPrice;
    private BigDecimal totalPrice;
    private ReservationStatus status;
    /** Payment deadline while the reservation is pending. */
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
