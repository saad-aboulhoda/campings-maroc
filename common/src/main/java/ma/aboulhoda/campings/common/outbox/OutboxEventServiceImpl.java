package ma.aboulhoda.campings.common.outbox;

import ma.aboulhoda.campings.common.event.base.DomainEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "common.outbox-event", name = "enabled", havingValue = "true")
public class OutboxEventServiceImpl implements OutboxEventService {
    private final OutboxEventRepo outboxEventRepo;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public OutboxEvent saveEvent(DomainEvent<?> event) {
        try {
            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateType(event.getAggregateType())
                    .aggregateId(event.getAggregateId())
                    .eventType(event.getEventType().name())
                    .payload(objectMapper.writeValueAsString(event))
                    .version(event.getVersion())
                    .topic(event.getTopic())
                    .timestamp(event.getTimestamp())
                    .build();
            OutboxEvent saved = outboxEventRepo.save(outboxEvent);
            log.info("Event [{}] saved to outbox with id [{}] for aggregate [{}]",
                    event.getEventType(), saved.getEventId(), event.getAggregateId());
            return saved;
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize event payload for aggregate " + event.getAggregateId(), e);
        }
    }
}
