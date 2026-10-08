package ma.aboulhoda.campings.common.event.reservation;

import ma.aboulhoda.campings.common.event.base.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationEvent implements DomainEvent<ReservationEventType> {
    public static final String TOPIC = "reservation-events";

    private String reservationId;
    private String camperId;
    private String hostId;
    private BigDecimal totalPrice;
    private ReservationEventType eventType;

    @Override
    public String getAggregateId() {
        return reservationId;
    }

    @Override
    public LocalDateTime getTimestamp() {
        return LocalDateTime.now();
    }

    @Override
    public String getAggregateType() {
        return "Reservation";
    }

    @Override
    public int getVersion() {
        return 1;
    }

    @Override
    public String getTopic() {
        return TOPIC;
    }
}
