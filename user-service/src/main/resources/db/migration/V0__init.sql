-- Credentials and roles live in Keycloak; this table keeps the profile, keyed by the Keycloak user id (sub).
create table users
(
    id         varchar(255) not null,
    first_name varchar(100) not null,
    last_name  varchar(100) not null,
    email      varchar(255) not null,
    phone      varchar(32),
    avatar_url varchar(512),
    created_at timestamp(6),
    updated_at timestamp(6),
    primary key (id),
    constraint uk_users_email unique (email)
);
