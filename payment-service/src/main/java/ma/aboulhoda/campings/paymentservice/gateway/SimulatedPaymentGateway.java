package ma.aboulhoda.campings.paymentservice.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Development provider: every charge succeeds except with the token {@value #DECLINED_TOKEN}.
 */
@Slf4j
@Component
public class SimulatedPaymentGateway implements PaymentGateway {
    public static final String DECLINED_TOKEN = "tok_declined";

    @Override
    public PaymentGatewayResult charge(BigDecimal amount, String currency, String paymentToken, String idempotencyKey) {
        if (DECLINED_TOKEN.equals(paymentToken)) {
            return PaymentGatewayResult.failed("The card was declined.");
        }
        String reference = "sim_" + UUID.randomUUID();
        log.info("Simulated charge of {} {} succeeded with reference {}", amount, currency, reference);
        return PaymentGatewayResult.succeeded(reference);
    }

    @Override
    public void refund(String providerReference, BigDecimal amount) {
        log.info("Simulated refund of {} for {}", amount, providerReference);
    }
}
