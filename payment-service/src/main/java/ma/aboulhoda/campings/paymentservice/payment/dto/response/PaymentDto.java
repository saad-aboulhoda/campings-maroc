package ma.aboulhoda.campings.paymentservice.payment.dto.response;

import ma.aboulhoda.campings.paymentservice.payment.util.PaymentMethod;
import ma.aboulhoda.campings.paymentservice.payment.util.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentDto {
    private String id;
    private String reservationId;
    private BigDecimal amount;
    private String currency;
    private PaymentMethod method;
    private PaymentStatus status;
    private String failureReason;
    private LocalDateTime createdAt;
}
