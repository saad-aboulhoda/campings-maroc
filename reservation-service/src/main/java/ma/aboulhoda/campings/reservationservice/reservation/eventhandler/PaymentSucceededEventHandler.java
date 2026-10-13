package ma.aboulhoda.campings.reservationservice.reservation.eventhandler;

import ma.aboulhoda.campings.common.event.payment.PaymentEvent;
import ma.aboulhoda.campings.common.system.listener.EventHandler;
import ma.aboulhoda.campings.reservationservice.reservation.ReservationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

@Component("PAYMENT_SUCCEEDED")
@RequiredArgsConstructor
public class PaymentSucceededEventHandler implements EventHandler {
    private final ObjectMapper objectMapper;
    private final ReservationService reservationService;

    @Override
    public void handle(Message<String> message) throws Exception {
        PaymentEvent event = objectMapper.readValue(message.getPayload(), PaymentEvent.class);
        reservationService.confirmPayment(event.getReservationId(), event.getPaymentId());
    }
}
