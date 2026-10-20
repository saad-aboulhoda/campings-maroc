create table conversation
(
    id              varchar(255) not null,
    reservation_id  varchar(255) not null,
    camper_id       varchar(255) not null,
    host_id         varchar(255) not null,
    last_message_at timestamp(6),
    created_at      timestamp(6),
    primary key (id),
    constraint uk_conversation_reservation unique (reservation_id)
);
create index idx_conversation_camper on conversation (camper_id);
create index idx_conversation_host on conversation (host_id);

create table message
(
    id              varchar(255)  not null,
    conversation_id varchar(255)  not null,
    sender_id       varchar(255)  not null,
    content         varchar(2000) not null,
    created_at      timestamp(6),
    primary key (id),
    constraint fk_message_conversation foreign key (conversation_id) references conversation (id)
);
create index idx_message_conversation_created on message (conversation_id, created_at);
