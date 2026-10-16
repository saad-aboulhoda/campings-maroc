create table payment
(
    id                 varchar(255)   not null,
    reservation_id     varchar(255)   not null,
    payer_id           varchar(255)   not null,
    amount             numeric(12, 2) not null,
    currency           varchar(3)     not null,
    method             varchar(32)    not null,
    status             varchar(32)    not null,
    provider_reference varchar(255),
    failure_reason     varchar(255),
    idempotency_key    varchar(100)   not null,
    created_at         timestamp(6),
    updated_at         timestamp(6),
    primary key (id),
    -- A retried request with the same key returns the first result instead of charging twice.
    constraint uk_payment_payer_idempotency unique (payer_id, idempotency_key)
);
create index idx_payment_reservation on payment (reservation_id);

create table outbox_event
(
    event_id       varchar(255) not null,
    aggregate_id   varchar(255) not null,
    aggregate_type varchar(100) not null,
    delivered      boolean      not null,
    event_type     varchar(100) not null,
    payload        text         not null,
    timestamp      timestamp(6),
    topic          varchar(255) not null,
    version        integer      not null,
    primary key (event_id)
);
create index idx_outbox_event_pending on outbox_event (delivered, timestamp);
