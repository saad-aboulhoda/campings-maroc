create table reservation
(
    id            varchar(255)   not null,
    camper_id     varchar(255)   not null,
    host_id       varchar(255)   not null,
    unit_id       varchar(255)   not null,
    unit_name     varchar(100),
    campsite_id   varchar(255)   not null,
    campsite_name varchar(150),
    check_in      date           not null,
    check_out     date           not null,
    guests        integer        not null,
    nightly_price numeric(10, 2) not null,
    total_price   numeric(12, 2) not null,
    status        varchar(32)    not null,
    expires_at    timestamp(6),
    payment_id    varchar(255),
    version       bigint         not null,
    created_at    timestamp(6),
    updated_at    timestamp(6),
    primary key (id),
    constraint ck_reservation_dates check (check_out > check_in),
    constraint ck_reservation_guests check (guests > 0)
);
create index idx_reservation_camper on reservation (camper_id);
create index idx_reservation_host on reservation (host_id);
create index idx_reservation_status_expires on reservation (status, expires_at);

-- One row per reserved night. The unique key is what makes double bookings impossible:
-- two transactions that try to take the same unit for the same night cannot both commit.
create table night_lock
(
    id             varchar(255) not null,
    unit_id        varchar(255) not null,
    night          date         not null,
    reservation_id varchar(255) not null,
    primary key (id),
    constraint uk_night_lock_unit_night unique (unit_id, night),
    constraint fk_night_lock_reservation foreign key (reservation_id) references reservation (id)
);
create index idx_night_lock_reservation on night_lock (reservation_id);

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
