create table campsite
(
    id          varchar(255)  not null,
    host_id     varchar(255)  not null,
    name        varchar(150)  not null,
    description varchar(2000),
    region      varchar(64)   not null,
    city        varchar(100)  not null,
    address     varchar(255),
    latitude    numeric(9, 6),
    longitude   numeric(9, 6),
    status      varchar(32)   not null,
    created_at  timestamp(6),
    updated_at  timestamp(6),
    primary key (id)
);
create index idx_campsite_status_region on campsite (status, region);
create index idx_campsite_host on campsite (host_id);

create table campsite_amenities
(
    campsite_id varchar(255) not null,
    amenity     varchar(64)  not null,
    primary key (campsite_id, amenity),
    constraint fk_campsite_amenities_campsite foreign key (campsite_id) references campsite (id)
);

create table unit
(
    id            varchar(255)   not null,
    campsite_id   varchar(255)   not null,
    name          varchar(100)   not null,
    type          varchar(32)    not null,
    capacity      integer        not null,
    nightly_price numeric(10, 2) not null,
    active        boolean        not null,
    created_at    timestamp(6),
    updated_at    timestamp(6),
    primary key (id),
    constraint fk_unit_campsite foreign key (campsite_id) references campsite (id),
    constraint ck_unit_capacity check (capacity > 0),
    constraint ck_unit_price check (nightly_price > 0)
);
create index idx_unit_campsite on unit (campsite_id);
