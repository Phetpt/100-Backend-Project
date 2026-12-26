# To-do List API

[![Todo API CI](https://github.com/Phetpt/100-Backend-Project/actions/workflows/todo-api-ci.yml/badge.svg?branch=main)](https://github.com/Phetpt/100-Backend-Project/actions/workflows/todo-api-ci.yml)

Create, complete, and delete tasks in a shared list. The API uses Java 25,
Spring Boot 4.2, and Spring JDBC with PostgreSQL 17. Flyway applies
[database migrations](src/main/resources/db/migration) on startup.

> **Local demo** — Anyone who can reach the API can edit all tasks. Keep it on localhost and use sample data.

## Quick start

Start Docker with Compose v2. From the repository root, use a macOS or Linux terminal with curl installed.

```bash
cd 01-todo-list-api
cp -n .env.example .env
```

For a new database, set `POSTGRES_PASSWORD` in `.env`. Keep the existing credentials if you already have a database volume. Never commit `.env`.

```bash
docker compose up --build -d --wait
base=http://127.0.0.1:8080
curl -fsS "$base/actuator/health/readiness"
```

Expect `{"status":"UP"}`. If a port is busy, change `API_PORT` or `POSTGRES_PORT` in `.env` (see the [example](.env.example)). Use the new API port in `base`.

## Try the API

In the same terminal, create a task and list the first two tasks.

```bash
curl -i "$base/api/todos" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Review API docs","description":"Check pagination"}'
curl -i "$base/api/todos?limit=2"
```

The POST returns `201 Created` with `"completed": false` and a `Location` header.
Copy the path from that header, then paste it at the prompt to mark your task complete.

```bash
printf 'Location path (e.g. /api/todos/42): '
read -r todo
curl -i -X PUT "$base$todo" \
  -H 'Content-Type: application/json' \
  -d '{"title":"Review API docs","description":"Check pagination","completed":true}'
```

## HTTP contract

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/todos` | 201 · Created task and `Location` |
| GET | `/api/todos` | 200 · Array of tasks, possibly empty |
| GET | `/api/todos/{id}` | 200 · One task |
| PUT | `/api/todos/{id}` | 200 · Replaced task |
| DELETE | `/api/todos/{id}` | 204 · Empty body |

- **Validation** — POST and PUT require a nonblank `title` (up to 200 characters). The optional `description` accepts up to 2,000 characters. PUT requires a boolean `completed` and clears the description if omitted or set to `null`.
- **Pagination** — Tasks are ordered by ascending ID. `after` must be nonnegative (default 0). Only tasks with IDs greater than `after` are returned. `limit` defaults to 20 and accepts 1–100. Follow the `Link` header with `rel="next"` until it disappears.
- **Errors** — [Problem Details](src/main/java/com/pongpat/todoapi/error/GlobalExceptionHandler.java) include a `code`, such as `VALIDATION_FAILED` (400) or `TODO_NOT_FOUND` (404).

## Local development

For [Swagger UI](http://localhost:8080/swagger-ui.html) and [OpenAPI JSON](http://localhost:8080/v3/api-docs), run the `local` profile with JDK 25 from `01-todo-list-api`. Compose disables both by default.

```bash
docker compose stop api
docker compose up -d --wait postgres
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The local app connects to `127.0.0.1:55432` by default. The container uses `postgres:5432`. Both access the same database. Press Ctrl+C to stop the local app.

## Tests and CI

With JDK 25 and Docker running, run the same verification as [GitHub Actions](../.github/workflows/todo-api-ci.yml) from the project directory.

```bash
./mvnw --batch-mode --no-transfer-progress clean verify
```

[Tests](src/test/java/com/pongpat/todoapi) check application startup and repository behavior against a temporary PostgreSQL instance managed by Testcontainers. CI uploads the JAR. Compose checks run locally.

## Health and shutdown

If startup fails, check `docker compose ps` and `docker compose logs --tail=80 api postgres`.
Readiness checks database connectivity. If PostgreSQL goes down, readiness can return 503 while `/actuator/health/liveness` still returns 200.

Run `docker compose down` to remove the containers and keep your tasks.
**Adding `-v` deletes the PostgreSQL volume and its data.**
