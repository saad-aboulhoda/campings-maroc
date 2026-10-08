package ma.aboulhoda.campings.common.event.base;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDateTime;

/**
 * Base contract for every event published through the outbox.
 */
public interface DomainEvent<T extends Enum<T>> {
    /** Identifier of the aggregate the event is about (reservation id, payment id). */
    @JsonIgnore
    String getAggregateId();

    /** Event type, also used as the message header that routes it to a handler. */
    T getEventType();

    @JsonIgnore
    LocalDateTime getTimestamp();

    @JsonIgnore
    String getAggregateType();

    @JsonIgnore
    int getVersion();

    /** Binding / topic name the event is published on. */
    @JsonIgnore
    String getTopic();
}
