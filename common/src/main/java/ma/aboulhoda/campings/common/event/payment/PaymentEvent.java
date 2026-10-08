package ma.aboulhoda.campings.common.event.payment;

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
public class PaymentEvent implements DomainEvent<PaymentEventType> {
    public static final String TOPIC = "payment-events";

    private String paymentId;
    private String reservationId;
    private String userId;
    private BigDecimal amount;
    private PaymentEventType eventType;

    @Override
    public String getAggregateId() {
        return paymentId;
    }

    @Override
    public LocalDateTime getTimestamp() {
        return LocalDateTime.now();
    }

    @Override
    public String getAggregateType() {
        return "Payment";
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
