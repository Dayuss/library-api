
# Library API

REST API for managing library borrowers, books, and borrowings — built with Spring Boot 3, PostgreSQL, and Flyway.

## Architecture

The codebase follows clean code with **Hexagonal Architecture (Ports & Adapters)**, keeping business logic isolated from frameworks and infrastructure:

```
domain/            → core business logic, no framework dependency
  model/               entities (Book, Borrower, Borrowing) with their own invariants
  port/in/             use case interfaces
  port/out/            repository interfaces
  exception/           domain-specific exceptions

application/service/  → use case implementations (orchestrates domain + ports)

infrastructure/        → adapters that implement the out-ports
  persistence/postgres/  JPA entities, repositories, mappers, adapters

interfaces/rest/       → adapters that drive the in-ports
  controller/            HTTP endpoints
  dto/                   request/response contracts
  mapper/                domain ↔ DTO conversion

common/exception/      → cross-cutting concern (global error handling)
```

## Database Design

This the database design for flow borrowers borrowing the books.
```mermaid
erDiagram
    BORROWERS ||--o{ BORROWINGS : makes
    BOOKS ||--o{ BORROWINGS : has

    BORROWERS {
        UUID id PK
        VARCHAR name
        VARCHAR email UK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BOOKS {
        UUID id PK
        VARCHAR isbn
        VARCHAR title
        VARCHAR author
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    BORROWINGS {
        UUID id PK
        UUID borrower_id FK
        UUID book_id FK
        TIMESTAMP borrowed_at
        TIMESTAMP returned_at
    }
```

## How to Run

Requires Docker and Docker Compose.

```bash
docker compose up -d --build
```

This starts Postgres on `localhost:5444` and the API on `localhost:8787`. Flyway runs the migrations automatically on startup. Stop everything with `docker compose down`.


The API listens on `http://localhost:8787` by default. Override via env vars if needed: `SERVER_PORT`, `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.

### Running tests

```bash
./mvnw test
```

## How to Use the API

Base URL: `http://localhost:8787`. All request/response bodies are JSON. A ready-to-import Postman collection is at [`postman_api_collection.json`](postman_api_collection.json) with every example for responses.

### Register a borrower

```
POST /api/borrowers
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john.doe@example.com"
}
```

`201 Created` →
```json
{ "id": "b1e...", "name": "John Doe", "email": "john.doe@example.com" }
```

### Register a book

```
POST /api/books
Content-Type: application/json

{
  "isbn": "978-3-16-148410-0",
  "title": "Clean Code",
  "author": "Robert C. Martin"
}
```

`201 Created` →
```json
{ "id": "a2f...", "isbn": "978-3-16-148410-0", "title": "Clean Code", "author": "Robert C. Martin" }
```

When registering the same ISBN with a **different** title or author is rejected with `422 Unprocessable Entity`.

### Get all books

```
GET /api/books
```

`200 OK` → array of book objects.

### Borrow a book

```
POST /api/v1/borrowers/{borrowerId}/borrowings
Content-Type: application/json

{
  "bookId": "a2f..."
}
```

`201 Created` →
```json
{
  "id": "c9d...",
  "borrowerId": "b1e...",
  "bookId": "a2f...",
  "borrowedAt": "2026-08-27T10:00:00Z",
  "returnedAt": null,
  "active": true
}
```

Fails with `404 Not Found` if the borrower or book (copy) doesn't exist, and `409 Conflict` if that specific copy is already on loan.

### Return a book

```
POST /api/v1/borrowers/{borrowerId}/borrowings/{borrowingId}/return
```

`200 OK` → the same borrowing, with `returnedAt` set and `active: false`. Fails with `404 Not Found` if the borrowing doesn't belong to that borrower, and `409 Conflict` if it was already returned.

### Error format

All handled errors return the same shape:

```json
{ "code": "RESOURCE_NOT_FOUND", "message": "Book not found: ..." }
```

`code` is one of `RESOURCE_NOT_FOUND` (404), `RESOURCE_CONFLICT` (409), or `BUSINESS_RULE_VIOLATION` (422). Request validation failures (missing/blank/malformed fields) return `400 Bad Request` from Spring's default validation handling.

## Assumptions

Requirements the task left open were resolved as follows:

- **No authentication/authorization.** The "borrower" is just a data record, not a login identity, its mean all endpoints are open. The borrowerID is filled by the api request or on the URL.
- **A "book" ID identifies one physical copy, not a title.** its mean the book can be duplicated same ISBN, title and author with different book ID. But when register book with same ISBN but the title and the author different with existing ISBN data, it will be rejected.
- **Email uniqueness is enforced per borrower** `409 Conflict` on duplicate registration.
- **Timestamps (`borrowedAt`, `returnedAt`, `createdAt`, `updatedAt`) are server-generated**, never accepted from the client, to prevent backdating loans.
- **No delete/update endpoints** for borrowers, books, or borrowings — the task only asks for register/list/borrow/return.

## Database Choice

**PostgreSQL** was chosen because:

- **Relational fit** — borrowers, books, and borrowings are linked by foreign keys, and the "one active loan per copy" rule maps to a real **DB constraint** (`idx_one_active_borrowing_per_book`), enforced even if application code has a bug.
- **ACID transactions** — borrowing must atomically check availability and create the loan record.
- **Flyway** — schema changes as versioned, reviewable SQL migrations (`src/main/resources/db/migration/`).
- Mainstream, well-supported, first-class Spring Data JPA integration.

## 12-Factor Conformance

| Factor | How it's applied |
|---|---|
| I. Codebase | Single git repo, one deployable app (this repo). |
| II. Dependencies | All dependencies declared in `pom.xml`, resolved by Maven — nothing relies on system-installed libraries. The `build` stage in [`Dockerfile`](Dockerfile) even vendors them via `mvn dependency:go-offline` before compiling. |
| III. Config | No config baked into code. `application.yml` reads everything (DB URL/credentials, server port) from environment variables with local-dev defaults — see `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `SERVER_PORT`. `docker-compose.yml` injects the container-network values for those same variables into the `app` service. |
| IV. Backing services | Postgres is attached purely via config (a URL) — swapping to a different Postgres instance (managed RDS, another host) needs no code change, only a different `SPRING_DATASOURCE_URL`. |
| V. Build, release, run | [`Dockerfile`](Dockerfile) is a **multi-stage build**: the `build` stage compiles `src/` into an executable jar with no environment coupling (a pure *build*), and the second stage copies only that jar into a minimal JRE image, which is *run* by injecting env vars at container start (`docker compose up`) — config is never baked into the image, so the same built image can run against different config for a different *release*. |
| VI. Processes | The app is stateless — no in-memory session or local file state. All state (borrowers, books, borrowings) lives in Postgres, so multiple instances of the `app` container could run behind a load balancer without coordination. |
| VII. Port binding | The app is self-contained and binds its own port via the embedded Tomcat server (`SERVER_PORT`, default `8787`) — no external web server/container is required to expose it. |
| VIII. Concurrency | Handled by the servlet container's thread-per-request model plus Postgres connection pooling (HikariCP, via Spring Boot default) — no assumption of a single process instance. |
| IX. Disposability | Spring Boot starts in seconds and shuts down on `SIGTERM` (Tomcat's graceful shutdown), so containers can be started/stopped rapidly — important for `docker compose up/down` and any future orchestrator (e.g. Kubernetes). |
| X. Dev/prod parity | The same `Dockerfile` and `docker-compose.yml` used to run Postgres+API locally are what would run in any other environment — only the injected env vars differ, not the artifact or the process. |
| XI. Logs | The app writes to stdout/stderr (Spring Boot default `System.out` logging), which is what `docker compose logs` / any container log driver expects — no app-managed log files. |
| XII. Admin processes | Schema migrations (Flyway) run as a one-off admin process against the same codebase and config on every startup, rather than being applied manually out-of-band. |