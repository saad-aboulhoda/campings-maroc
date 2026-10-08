package ma.aboulhoda.campings.common.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "common.outbox-event", name = "enabled", havingValue = "true")
public class OutboxEventProcessorTaskImpl implements OutboxEventProcessorTask {
    private final OutboxEventRepo outboxEventRepo;
    private final StreamBridge streamBridge;

    @Override
    @Scheduled(fixedRateString = "${common.outbox-event.processor.task.fixed-rate:5000}")
    @Transactional
    public void processEvents() {
        for (OutboxEvent event : outboxEventRepo.findTop10ByDeliveredOrderByTimestampAsc(false)) {
            try {
                boolean sent = streamBridge.send(event.getTopic(), toMessage(event));
                if (!sent) {
                    log.warn("Outbox event {} was not accepted by the binder, will retry", event.getEventId());
                    continue;
                }
                event.setDelivered(true);
                outboxEventRepo.save(event);
                log.info("Outbox event {} delivered to {}", event.getEventId(), event.getTopic());
            } catch (RuntimeException e) {
                log.error("Error relaying outbox event {}", event.getEventId(), e);
            }
        }
    }

    private Message<String> toMessage(OutboxEvent event) {
        return MessageBuilder.withPayload(event.getPayload())
                .setHeader("eventId", event.getEventId())
                .setHeader("eventType", event.getEventType())
                .setHeader("aggregateId", event.getAggregateId())
                .setHeader("aggregateType", event.getAggregateType())
                .setHeader("version", event.getVersion())
                .build();
    }
}
