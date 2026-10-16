package ma.aboulhoda.campings.paymentservice.gateway;

import java.math.BigDecimal;

/**
 * Port to the payment provider. Swap the simulated implementation for a real one (CMI, Stripe, ...)
 * without touching the payment logic.
 */
public interface PaymentGateway {
    PaymentGatewayResult charge(BigDecimal amount, String currency, String paymentToken, String idempotencyKey);

    void refund(String providerReference, BigDecimal amount);
}
