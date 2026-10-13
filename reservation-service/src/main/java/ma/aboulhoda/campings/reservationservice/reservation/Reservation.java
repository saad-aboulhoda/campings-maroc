package ma.aboulhoda.campings.reservationservice.reservation;

import ma.aboulhoda.campings.reservationservice.reservation.util.ReservationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String camperId;
    private String hostId;
    private String unitId;
    private String unitName;
    private String campsiteId;
    private String campsiteName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private int guests;
    @Column(precision = 10, scale = 2)
    private BigDecimal nightlyPrice;
    @Column(precision = 12, scale = 2)
    private BigDecimal totalPrice;
    @Enumerated(EnumType.STRING)
    private ReservationStatus status;
    private LocalDateTime expiresAt;
    private String paymentId;

    /** Guards status changes: a payment and the expiry job cannot both win. */
    @Version
    private long version;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean involves(String userId) {
        return userId.equals(camperId) || userId.equals(hostId);
    }
}
