#!/bin/bash
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE DATABASE user_service;
    CREATE DATABASE listing_service;
    CREATE DATABASE reservation_service;
    CREATE DATABASE payment_service;
    CREATE DATABASE messaging_service;
    CREATE DATABASE keycloak;
EOSQL
