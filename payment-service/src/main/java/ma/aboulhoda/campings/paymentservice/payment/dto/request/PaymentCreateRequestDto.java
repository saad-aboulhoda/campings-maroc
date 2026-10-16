package ma.aboulhoda.campings.paymentservice.payment.dto.request;

import ma.aboulhoda.campings.paymentservice.payment.util.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PaymentCreateRequestDto {
    @NotBlank(message = "The reservation id is required")
    private String reservationId;
    @NotNull(message = "The payment method is required")
    private PaymentMethod method;
    /** Token from the provider's checkout form. Card details never reach this service. */
    @NotBlank(message = "The payment token is required")
    @Size(max = 255, message = "The payment token is too long")
    private String paymentToken;
}
