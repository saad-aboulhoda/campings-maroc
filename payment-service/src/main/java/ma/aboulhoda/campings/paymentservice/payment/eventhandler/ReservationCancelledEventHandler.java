package ma.aboulhoda.campings.paymentservice.payment.eventhandler;

import ma.aboulhoda.campings.common.event.reservation.ReservationEvent;
import ma.aboulhoda.campings.common.system.listener.EventHandler;
import ma.aboulhoda.campings.paymentservice.payment.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

/** A cancelled reservation gets its money back. */
@Component("RESERVATION_CANCELLED")
@RequiredArgsConstructor
public class ReservationCancelledEventHandler implements EventHandler {
    private final ObjectMapper objectMapper;
    private final PaymentService paymentService;

    @Override
    public void handle(Message<String> message) throws Exception {
        ReservationEvent event = objectMapper.readValue(message.getPayload(), ReservationEvent.class);
        paymentService.refundReservation(event.getReservationId());
    }
}
