# Movie Reservation System

A backend service for browsing movies, scheduling showtimes, and reserving seats — built as a hands-on project to work through real-world data modeling, concurrency control, and authentication design in Spring Boot.

> **Status:** Under active development. Data model, concurrency strategy, and auth architecture are fully designed; implementation is in progress.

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

- **Auth & Roles** — signup/login, JWT-based authentication, `ADMIN` / `REGULAR` role distinction. Admins can promote other users.
- **Movie Management** — admins can create, update, and delete movies. Movies support multiple genres (many-to-many).
- **Showtime Scheduling** — movies are scheduled on specific screens at specific times; no two showtimes may overlap on the same screen.
- **Seat Reservation** — users browse available seats for a showtime and reserve them, with protection against double-booking under concurrent load.
- **Reservation Management** — users can view and cancel their own upcoming reservations.
- **Admin Reporting** — admins can view all reservations, capacity, and revenue.

---

## Architecture & Design Highlights

### Data Model

Core entities: `User`, `Movie`, `Genre`, `Movie_Genre`, `Screen`, `Seat`, `Showtime`, `Reservation`, `ReservationSeat`.

Key modeling decisions:
- **Seats belong to a `Screen`**, not to a `Showtime` — seats are a fixed physical property of a screen and are reused across every showtime scheduled on it. Availability is a *derived* relationship, computed by checking `ReservationSeat` against a given showtime.
- **No `Theater` entity** — this project models a single theater with multiple screens, so a theater-level table would only ever hold one row.
- **`ReservationSeat` duplicates `showtime_id`** (also reachable via `Reservation`) specifically so a database-level `UNIQUE(showtime_id, seat_id)` constraint can enforce "no double-booking" directly — a unique constraint can only see columns within its own table.
- All timestamps use Postgres `TIMESTAMPTZ` (not `TIMESTAMP`) so showtime scheduling is unambiguous regardless of server/client time zone.

### Concurrency & Overbooking Prevention

Seat reservation uses layered protection:

1. **Pessimistic locking** at the application layer when a reservation attempt starts, since popular showtimes see genuine contention on specific seats (not just high overall demand).
2. **`PENDING` status + `expires_at` timestamp** on `Reservation` — clicking "reserve" creates a short-lived hold (not a long-held DB transaction) that blocks the seat for other users until it's confirmed or expires.
3. **`UNIQUE(showtime_id, seat_id)` constraint** on `ReservationSeat` as an absolute, database-enforced backstop against double-booking, regardless of application-layer logic.
4. **Scheduled sweep job** (`@Scheduled`) that periodically flips stale `PENDING` reservations to `EXPIRED` for reporting/data cleanliness — availability itself is always checked live against `expires_at`, so correctness never depends on the sweep job's timing.
5. Reservation confirmation uses a **conditional `UPDATE ... WHERE status = 'PENDING'`** (checking rows-affected) rather than a blind entity save, to avoid a race between checkout completion and the expiry sweep.

### Auth

- **JWT-based, stateless** — no server-side session storage.
- **Access token** (short-lived, ~15–30 min) — sent as `Authorization: Bearer <token>`, verified via a custom `JwtAuthFilter` (extends `OncePerRequestFilter`, registered manually rather than as a `@Component` to avoid double-registration in the filter chain).
- **Refresh token** (long-lived, ~7 days) — stateless JWT, used to silently renew the access token; no revocation table, since this project has no financial/e-commerce risk profile to justify the added complexity.
- **HS256** signing algorithm (single shared secret) — appropriate since one application both signs and verifies its own tokens. RSA is a planned future learning exercise once the HS256 flow is working end-to-end.
- Tokens are returned in the response body (no cookies), since this is a backend-only project with no specific frontend client yet.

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

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true

   jwt.secret=your_hs256_secret_key
   jwt.access-token-expiration-ms=1800000
   jwt.refresh-token-expiration-ms=604800000
   ```
   > Replace placeholders with real values. Do not commit real secrets — use environment variables or a `.env`-style override for anything beyond local development.

4. Build and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

---

## Project Status

- [x] Entity-relationship design (all entities, keys, constraints, indexes)
- [x] Seat concurrency & overbooking prevention strategy
- [x] Auth architecture (JWT access/refresh flow, Spring Security wiring)
- [x] Project scaffolding (Maven, dependencies, Postgres connection)
- [x] `User` entity + repository
- [x] Auth endpoints (`/auth/signup`, `/auth/login`, `/auth/refresh`)
- [x] Movie & Genre management (admin CRUD)
- [x] Showtime scheduling
- [x] Seat reservation endpoints
- [x] Reservation management (view/cancel)
- [x] Admin reporting

---

## Author

Saketh Balijepalli