package ma.aboulhoda.campings.common.system.listener;

import org.springframework.messaging.Message;

/**
 * Handles one event type. Register implementations as beans named after the event type,
 * for example {@code @Component("PAYMENT_SUCCEEDED")}.
 */
@FunctionalInterface
public interface EventHandler {
    void handle(Message<String> message) throws Exception;
}
