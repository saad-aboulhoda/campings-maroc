package ma.aboulhoda.campings.common.outbox;

import ma.aboulhoda.campings.common.event.base.DomainEvent;

public interface OutboxEventService {
    OutboxEvent saveEvent(DomainEvent<?> event);
}
