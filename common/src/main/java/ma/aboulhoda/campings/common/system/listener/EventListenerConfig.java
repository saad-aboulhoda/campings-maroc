package ma.aboulhoda.campings.common.system.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;

import java.util.Map;
import java.util.function.Consumer;

@Slf4j
@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "common.system.listener", name = "enabled", havingValue = "true")
public class EventListenerConfig {
    private final Map<String, EventHandler> eventHandlers;

    @Bean
    public Consumer<Message<String>> consumer() {
        return message -> {
            String eventId = message.getHeaders().get("eventId", String.class);
            String eventType = message.getHeaders().get("eventType", String.class);
            EventHandler handler = eventType == null ? null : eventHandlers.get(eventType);
            if (handler == null) {
                log.debug("No handler for event type {} (event {})", eventType, eventId);
                return;
            }
            try {
                handler.handle(message);
                log.info("Event {} of type {} handled", eventId, eventType);
            } catch (Exception e) {
                log.error("Handling event {} failed, rethrowing for binder retry", eventId, e);
                throw new IllegalStateException("Message processing failed for event " + eventId, e);
            }
        };
    }
}
