# Movie Reservation System

A backend service for browsing movies, scheduling showtimes, and reserving seats — built as a hands-on project to work through real-world data modeling, concurrency control, and authentication design in Spring Boot.

> Based on the [Movie Reservation System](https://roadmap.sh/projects/movie-reservation-system) project brief from [roadmap.sh](https://roadmap.sh).

> **Status:** Core backend feature-complete. Every planned endpoint is implemented end-to-end, including the full seat-reservation concurrency flow, JWT auth, and admin reporting. One known gap remains before the app is usable out of the box (see **Known Gaps**). Automated tests cover seat reservation only.

---

## Tech Stack

| Layer | Choice |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.0 (Spring Framework 7) |
| Web | Spring Web (`spring-boot-starter-webmvc`) |
| Persistence | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Security | Spring Security 7 |
| Auth | JWT (JJWT library), HS256 signing |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Build Tool | Maven |
| Boilerplate | Lombok |

---

## Features

- **Auth & Roles** — signup/login, JWT-based authentication (short-lived access token + long-lived refresh token), `ADMIN` / `REGULAR` role distinction. Admins can promote other users to admin.
- **Genre Management** — admins create genres independently; movies reference them by ID (many-to-many), avoiding free-text duplication like "Sci-Fi" vs "Sci Fi".
- **Movie Management** — full CRUD. Movies support multiple genres.
- **Screen & Seat Management** — admins define a screen's row/seat layout in a single request; every seat is generated automatically, so seat count can never drift out of sync with the declared layout.
- **Showtime Scheduling** — movies scheduled on specific screens at specific times, with an application-level check preventing overlapping showtimes on the same screen. Browsable by date.
- **Seat Reservation** — users view available seats for a showtime and reserve them. Booking uses pessimistic row-level locking plus a re-verification check performed *under* that lock, backed by a database-level unique constraint as a hard, unconditional guarantee against double-booking.
- **Reservation Lifecycle** — a booking starts as a short-lived `PENDING` hold with an expiry timestamp; it must be explicitly confirmed within that window, and a scheduled background job automatically expires abandoned holds.
- **Reservation Management** — users view their own reservations and cancel upcoming (not-yet-started) ones.
- **Admin Reporting** — total revenue (all-time or date-ranged) and per-showtime seat capacity.

---

## Architecture & Design Highlights

### Data Model

Core entities: `User`, `Movie`, `Genre`, `Movie_Genre`, `Screen`, `Seat`, `Showtime`, `Reservation`, `ReservationSeat`.

Key modeling decisions:
- **Seats belong to a `Screen`**, not to a `Showtime` — seats are a fixed physical property of a screen and are reused across every showtime scheduled on it.
- **No `Theater` entity** — this project models a single theater with multiple screens.
- **`ReservationSeat` duplicates `showtime_id`** (also reachable via `Reservation`) specifically so a database-level `UNIQUE(showtime_id, seat_id)` constraint can enforce "no double-booking" directly — a constraint can only see columns within its own table.
- All timestamps use Postgres `TIMESTAMPTZ`. Schema is hand-written (`schema.sql`), not Hibernate-generated (`ddl-auto=validate`), so every constraint is exact and intentional.
- Foreign keys use `RESTRICT` by default (protects historical/financial data from silent cascading deletes); only pure join/composition relationships (`Movie_Genre`, `ReservationSeat → Reservation`) use `CASCADE`.

### Concurrency & Overbooking Prevention — fully implemented, not just designed

1. **Pessimistic locking** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) on the requested `Seat` rows the moment a reservation attempt starts — concurrent attempts on the same seats now genuinely serialize rather than race.
2. **Re-verification under the lock** — after acquiring the lock, availability is re-checked against `ReservationSeat` before anything is written. This is the step that actually catches a conflict; the lock alone only serializes access, it doesn't prevent it.
3. **`PENDING` status + `expires_at` timestamp** on `Reservation` — a short-lived hold, not a long-held database transaction. Availability is always checked live against this timestamp.
4. **`UNIQUE(showtime_id, seat_id)`** on `ReservationSeat` — an absolute, database-enforced backstop against double-booking, independent of application logic.
5. **Scheduled sweep job** (`ReservationExpiryJob`, `@Scheduled` every 60s) — bulk-flips stale `PENDING` reservations to `EXPIRED` for reporting/data cleanliness. Correctness never depends on this job's timing, since availability queries check `expires_at` directly.
6. **Confirmation race fix** — confirming a reservation uses a conditional `UPDATE ... WHERE status = 'PENDING' AND expires_at > now()`, checking rows-affected, rather than a blind entity save — closing the race between a user completing checkout and the sweep job expiring the same hold.

### Auth

- **JWT-based, stateless** — no server-side session storage.
- **Access token** (~30 min) — verified via a custom `JwtAuthFilter`.
- **Refresh token** (~7 days) — stateless JWT, no revocation table (accepted trade-off given this project's risk profile). Re-fetches the user's *current* role from the database on every refresh, bounding role-staleness to the access token's short lifetime.
- **HS256** signing. RSA is a deliberately deferred future learning exercise.
- Tokens returned in the response body (no cookies).

### Reporting

- **Revenue** is defined as the sum of `totalAmount` across `CONFIRMED` reservations only, scoped by `Reservation.createdAt` when a date range is given (point-of-sale accounting, not showtime date).
- **Capacity** is per-showtime: booked seats (from `ReservationSeat`) against the screen's total seat count.

---

## Known Gaps

- **No path to create the first admin user.** Signup always assigns `REGULAR`, and promoting a user to `ADMIN` itself requires an existing admin — so every admin-only endpoint is currently unreachable from a fresh database. The spec anticipated this ("create the initial admin using seed data"), but that seed mechanism hasn't been built yet. Workaround until then: manually run `UPDATE users SET role = 'ADMIN' WHERE email = '...';` after your first signup.
- **Automated tests cover seat reservation only.** `SeatReservationTest` needs PostgreSQL and a database called `movie_reservation_test` (`createdb movie_reservation_test`), or set `TEST_DATABASE_URL`.

## Deferred / Future Enhancements

- RSA (`RS256`) signing, as a follow-up exercise once HS256 is solid.
- Refresh-token rotation and/or a revocation table, if this project ever handles real financial data.
- Flyway/Liquibase migrations, replacing the current hand-written `schema.sql`.
- Postgres `EXCLUDE` constraint (range types) as a DB-level backstop for showtime overlap prevention, alongside the current application-level check.

---

## Getting Started

### Prerequisites

- Java 17+
- Maven
- PostgreSQL (running locally or accessible remotely)

### Setup

1. Clone the repository:
   ```bash
   git clone <repo-url>
   cd moviereservationsystem
   ```

2. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE movie_reservation_db;
   ```

3. Configure `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/movie_reservation_db
   spring.datasource.username=your_db_username
   spring.datasource.password=your_db_password

   spring.jpa.hibernate.ddl-auto=validate
   spring.jpa.show-sql=true

   # schema.sql is the source of truth for the DB schema, not Hibernate —
   # this tells Spring Boot to actually run it against a real (non-embedded) DB.
   spring.sql.init.mode=always

   # Generate with: openssl rand -base64 32
   jwt.secret=your_base64_encoded_256_bit_secret
   jwt.access-token-expiration-ms=1800000
   jwt.refresh-token-expiration-ms=604800000

   reservation.hold-duration-minutes=3
   ```
   > Replace placeholders with real values. Do not commit real secrets.

4. Make sure `src/main/resources/schema.sql` is present (defines all tables, constraints, and indexes).

5. Build and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

6. **Bootstrap an admin** (see Known Gaps above) — sign up normally via `POST /auth/signup`, then manually promote that user to `ADMIN` directly in the database before any admin endpoints will work.

---

## Project Status

- [x] Entity-relationship design, all entities, keys, constraints, indexes
- [x] Seat concurrency & overbooking prevention — fully implemented
- [x] Auth — signup, login, refresh, JWT, role-based authorization
- [x] Genre management
- [x] Movie management (full CRUD)
- [x] Screen & Seat management
- [x] Showtime scheduling, overlap prevention, date-filtered browsing
- [x] Full reservation flow — availability, create, confirm, view, cancel
- [x] Scheduled hold-expiry job
- [x] Admin user promotion
- [x] Admin reporting — revenue, capacity
- [x] Initial admin bootstrap / seed data
- [ ] Automated tests (seat reservation done)

## Author

Saketh Balijepalli

## Project Source

[roadmap.sh — Movie Reservation System](https://roadmap.sh/projects/movie-reservation-system)