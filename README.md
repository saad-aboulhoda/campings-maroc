# Campings Maroc Server

Backend of Campings Maroc, a booking platform for campsites in Morocco: hosts list their campsites and
bookable units (tent pitches, caravan pitches, bungalows, glamping tents), campers search, book and pay,
and both sides talk about a reservation in a conversation thread.

Built as Spring Boot 3.4 microservices on Java 21, with Keycloak for identity and Kafka for events.
The web client lives in [campings-maroc-frontend](https://github.com/saad-aboulhoda/campings-maroc-frontend).

## Architecture

```
                 Angular app ── login ──> Keycloak (realm campings-maroc)
                      │ Bearer JWT
                      v
                 API Gateway  (JWT check, roles, rate limit, X-User-* headers)
                      │ lb:// via Eureka
   ┌──────────┬───────┴──────┬──────────────┬───────────────┐
   v          v              v              v               v
 user     listing       reservation      payment        messaging
 service  service       service          service        service
   │          ^   Feign     │   ^  Kafka      │
   │          └─────────────┘   └─────────────┘
   └── Keycloak Admin API
```

| Service | Port | Responsibility |
|---|---|---|
| discovery-server | 8761 | Eureka service registry |
| api-gateway | 8080 | Single entry point. Validates Keycloak tokens, enforces roles per route, rate limits with Redis, forwards the caller as `X-User-Id`, `X-User-Email`, `X-User-Roles` |
| user-service | 8091 | Sign-up (creates the Keycloak account and assigns realm roles), profiles, becoming a host |
| listing-service | 8092 | Campsites, units, search by region, city, unit type, group size and amenity, availability for given dates |
| reservation-service | 8093 | Reservations and the night-level inventory that prevents double bookings, payment deadline, cancellations |
| payment-service | 8094 | Idempotent payments through a provider port, refunds |
| messaging-service | 8095 | One conversation per reservation between the camper and the host |

Each service owns its PostgreSQL database (schema managed by Flyway). Services call each other through
OpenFeign clients from the `common` module, guarded by Resilience4j circuit breakers. Events go through a
transactional outbox and Spring Cloud Stream on Kafka, so a state change and its event commit together.

### Package layout

Every service follows the same feature-first layout:

```
reservation/
  Reservation.java                 entity
  ReservationRepo.java             Spring Data repository
  ReservationService(Impl).java    business rules
  ReservationWeb.java              public REST API (/v1/...)
  ReservationWebInternal.java      service-to-service API (/internal/...)
  converter/                       entity <-> DTO
  dto/request, dto/response
  eventhandler/                    Kafka event handlers, one bean per event type
  util/                            enums
system/config                      Spring configuration
```

Every response is wrapped in `Result<T>` (`flag`, `code`, `message`, `data`), and errors are mapped in one
`GlobalExceptionHandler`. The OpenAPI document of each service is at `/v3/api-docs` and Swagger UI at
`/swagger-ui.html`.

## Booking flow and double-booking protection

1. The camper picks a unit and dates. `POST /v1/reservations` loads the unit from listing-service (price,
   capacity, host, whether it is bookable) and prices the stay on the server.
2. In one transaction the reservation is saved as `PENDING_PAYMENT` and every night of the stay is written
   to `night_lock`, a table with a **unique key on `(unit_id, night)`**. If another request took any of those
   nights first, the insert fails and the camper gets `409 Conflict`. The database key is the guard, so this
   holds under concurrent requests and across several instances of the service; a test starts eight
   requests for the same nights at once and checks that exactly one wins.
3. The reservation holds its nights for 15 minutes. `POST /v1/payments` (with an `Idempotency-Key` header)
   charges the amount taken from the reservation, never from the client. A retried request with the same key
   returns the first payment instead of charging twice.
4. `PAYMENT_SUCCEEDED` confirms the reservation. Unpaid reservations expire and release their nights.
   Cancelling releases them too and publishes `RESERVATION_CANCELLED`, which makes payment-service refund.
   A payment that arrives after its reservation expired is refunded automatically.

Check-out day is not a reserved night, so back-to-back stays on the same unit are allowed.

## Roles

Roles are Keycloak realm roles, mapped by the gateway to `ROLE_*` authorities.

| Role | Can |
|---|---|
| `CAMPER` | Search, book, pay, cancel, message hosts. Every account has it. |
| `HOST` | Create and publish campsites and units, see reservations for their campsites. Chosen at sign-up or later with `POST /v1/users/me/host`. |
| `ADMIN` | Reserved for moderation endpoints under `/v1/admin/**`. |

A host can only change their own campsites; the services check ownership on top of the gateway's role check.

## Running locally

Requirements: JDK 21 and Docker.

```bash
cp .env.example .env            # then set the passwords
./mvnw package -DskipTests      # the Dockerfiles copy target/*.jar
docker compose up -d --build
```

Keycloak starts on http://localhost:8180 and imports `docker/keycloak/campings-maroc-realm.json`
(realm, roles, the `campings-web` public client and the `user-service` service account).

Create an account and get a token:

```bash
curl -X POST http://localhost:8080/v1/users -H 'Content-Type: application/json' \
  -d '{"firstName":"Amina","lastName":"Idrissi","email":"amina@example.com","password":"Choose-a-strong-one1","accountType":"HOST"}'

curl -X POST http://localhost:8180/realms/campings-maroc/protocol/openid-connect/token \
  -d grant_type=password -d client_id=campings-web \
  -d username=amina@example.com -d password='Choose-a-strong-one1'
```

Use the `access_token` as `Authorization: Bearer ...` on the gateway. The password grant is enabled for
local testing only; the web app uses the authorization code flow with PKCE.

To run one service from the IDE without Docker, start it with the default `dev` profile (in-memory H2,
Flyway migrations applied at startup).

Observability (Loki, Prometheus, Tempo, Grafana) is in `compose.dev.yml`:

```bash
docker compose -f compose.dev.yml up -d
```

## Tests

```bash
./mvnw verify
```

Unit tests cover the business rules of each service with Mockito. `InventoryServiceImplTest` runs against
the real Flyway schema on H2, including the concurrent booking test. Each service also has a test that
starts the full application context. GitHub Actions runs the build for every service on each push.

## License

MIT
