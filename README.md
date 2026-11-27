# RelayForge

RelayForge is a distributed, fault-tolerant platform for workflow orchestration and asynchronous
job execution. Teams define multi-step workflows once. RelayForge runs them on schedule or on
demand, retries failures automatically, and shows every execution in real time.

> **Status: Phase 1, project foundation.** The repository contains the architecture, security,
> persistence, observability, CI and UI-shell foundations. Workflow execution, scheduling, workers
> and retries are not implemented yet; see the [roadmap](#development-roadmap).

## Core user benefits

- **Automate multi-step processes.** Replace manual runbooks and cron scripts with versioned
  workflows.
- **Recover from failures automatically.** Durable state in PostgreSQL means a crash or redeploy
  never loses track of in-flight work.
- **See what is happening.** Live execution status, structured logs with correlation IDs, and
  Prometheus/Grafana metrics.
- **Isolate teams and customers.** Organization-based tenancy is built into the data model from
  the start.

## Technology stack

| Area           | Technology                                                                                 |
| -------------- | ------------------------------------------------------------------------------------------ |
| Backend        | Java 21, Spring Boot 4.2 (Web MVC, Security 7, Data JPA / Hibernate 7, Data Redis, Actuator, Validation), Flyway 12, PostgreSQL 18, Redis 8, Micrometer + Prometheus, springdoc-openapi 3.2, SLF4J + Logback |
| Backend tests  | JUnit 6, Mockito 5, Spring Boot Test, Spring Security Test, Testcontainers 2              |
| Frontend       | Next.js 16 (App Router), React 19, TypeScript 6 (strict), Tailwind CSS 4, shadcn/ui, TanStack Query 5, Zustand 5, Axios, React Hook Form, Zod 4, Lucide, next-themes |
| Frontend tools | pnpm 11, ESLint 9 (`eslint-config-next`), Prettier, Vitest 5, React Testing Library       |
| Infrastructure | Docker (multi-stage, non-root images), Docker Compose, GitHub Actions, Prometheus 3, Grafana 13 |

## Architecture overview

- **Modular monolith** ([ADR 0001](docs/decisions/0001-modular-monolith.md)): one Spring Boot
  deployable with domain modules under `com.relayforge.modules`. API, scheduler and worker
  runtimes can later run as separate processes from the same artifact
  ([ADR 0005](docs/decisions/0005-worker-runtime-separation.md)).
- **PostgreSQL is the source of truth** ([ADR 0002](docs/decisions/0002-postgresql-source-of-truth.md)).
  Flyway owns the schema.
- **Redis is for caching and signaling only** ([ADR 0003](docs/decisions/0003-redis-for-caching-and-signaling.md)).
- **No message broker yet** ([ADR 0004](docs/decisions/0004-defer-distributed-messaging.md)).
- **Stateless, deny-by-default security** with bearer JWTs. Errors use RFC 9457 Problem Details.

Details: [architecture overview](docs/architecture/overview.md) ·
[module structure](docs/architecture/module-structure.md) ·
[database conventions](docs/architecture/database-conventions.md) ·
[API conventions](docs/api/conventions.md)

## Project structure

```
relay-forge/
├── backend/                     Spring Boot application (Maven Wrapper, Dockerfile)
│   └── src/main/java/com/relayforge/
│       ├── config/              Security, CORS, OpenAPI, JPA auditing, filters, typed properties
│       ├── shared/              exception · response · security · persistence · web · validation · util
│       └── modules/             auth · user · organization · project · workflow · execution ·
│                                scheduler · worker · notification · audit · system
├── frontend/                    Next.js application (pnpm, Dockerfile)
│   └── src/
│       ├── app/                 Routes, layouts, error/loading boundaries, providers
│       ├── components/          ui (shadcn) · common (states) · layout (shell)
│       ├── features/            auth · dashboard · workflows · executions · workers · settings · system
│       ├── services/api/        Axios client, Problem Details → ApiError
│       ├── stores/              Zustand stores
│       ├── config/              Validated env, navigation
│       ├── lib/ · types/ · styles/
├── infrastructure/
│   ├── docker/                  Production Compose override
│   └── monitoring/              Prometheus config, Grafana provisioning and dashboard
├── docs/                        architecture · api · decisions (ADRs)
├── scripts/                     setup-env.sh, generate-secret.sh
├── .github/workflows/           backend.yml · frontend.yml · docker.yml
├── docker-compose.yml
├── .env.example · .editorconfig · .gitattributes · .gitignore
└── Makefile
```

## Prerequisites

| Tool           | Version                  | Used for                               |
| -------------- | ------------------------ | -------------------------------------- |
| JDK            | 21                       | Backend (`JAVA_HOME` must point to it) |
| Node.js        | 24 LTS                   | Frontend                               |
| pnpm           | 11 (via `corepack enable`) | Frontend dependencies                |
| Docker Engine  | 24+ with Compose v2.24+  | PostgreSQL, Redis, Testcontainers, full stack |
| make           | optional                 | Shortcuts; every target is a plain command |

Maven itself is not required: `backend/mvnw` downloads Maven 3.9.16 on first use.

## Local development

Dependencies run in Docker; the backend and frontend run on your machine.

```bash
# 1. Environment: creates .env and frontend/.env.local with generated secrets
./scripts/setup-env.sh                 # or: make env

# 2. PostgreSQL + Redis (bound to 127.0.0.1)
docker compose up -d --wait postgres redis          # or: make deps-up

# 3. Backend on http://localhost:8080 (reads ../.env through the dev profile)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # Windows: mvnw.cmd ...

# 4. Frontend on http://localhost:3000
cd frontend
pnpm install          # first run creates pnpm-lock.yaml: commit it
pnpm dev
```

The top bar and dashboard show **API online** when the frontend can reach
`GET /api/v1/system/status`.

## Docker setup

```bash
cp .env.example .env    # then replace every change-me value (or run ./scripts/setup-env.sh)

docker compose --profile app up -d --build --wait                        # full stack
docker compose --profile app --profile monitoring up -d --build --wait   # + Prometheus, Grafana
docker compose --profile app --profile monitoring down                   # stop (volumes kept)
```

| Service    | URL                                 | Exposure                  |
| ---------- | ----------------------------------- | ------------------------- |
| Frontend   | <http://localhost:3000>             | host                      |
| Backend    | <http://localhost:8080/api/v1>      | host                      |
| Actuator   | <http://localhost:8081/actuator/health> | 127.0.0.1             |
| PostgreSQL | `localhost:5432`                    | 127.0.0.1                 |
| Redis      | `localhost:6379`                    | 127.0.0.1                 |
| Prometheus | <http://localhost:9090>             | 127.0.0.1                 |
| Grafana    | <http://localhost:3001>             | 127.0.0.1 (`GRAFANA_ADMIN_*`) |

Production-style run: no PostgreSQL, Redis or actuator ports, an internal-only data network, and
the `prod` profile:

```bash
docker compose -f docker-compose.yml -f infrastructure/docker/docker-compose.prod.yml \
  --profile app up -d --build --wait
```

The frontend image bakes `NEXT_PUBLIC_*` values in at build time. Rebuild it after changing them.

## Environment variables

Root `.env` (used by Compose and the backend `dev` profile):

| Variable                 | Required | Default                        | Description                                        |
| ------------------------ | -------- | ------------------------------ | -------------------------------------------------- |
| `DB_HOST`                |          | `localhost`                    | PostgreSQL host (`postgres` inside Compose)        |
| `DB_PORT`                |          | `5432`                         | PostgreSQL port                                    |
| `DB_NAME`                | yes      | `relayforge`                   | Database name                                      |
| `DB_USERNAME`            | yes      |                                | Database user                                      |
| `DB_PASSWORD`            | yes      |                                | Database password                                  |
| `DB_POOL_MAX_SIZE`       |          | `10`                           | Hikari maximum pool size                           |
| `DB_POOL_MIN_IDLE`       |          | `2`                            | Hikari minimum idle connections                    |
| `REDIS_HOST`             |          | `localhost`                    | Redis host                                         |
| `REDIS_PORT`             |          | `6379`                         | Redis port                                         |
| `REDIS_PASSWORD`         | Compose  | empty                          | Redis password                                     |
| `REDIS_SSL_ENABLED`      |          | `false`                        | TLS to Redis                                       |
| `SPRING_PROFILES_ACTIVE` | yes      | `dev` in Compose               | `dev` or `prod`                                    |
| `SERVER_PORT`            |          | `8080`                         | API port                                           |
| `MANAGEMENT_SERVER_PORT` |          | = `SERVER_PORT` (`8081` in prod) | Actuator port                                    |
| `JWT_SECRET`             | yes      |                                | HS256 key, ≥ 32 chars, not a placeholder           |
| `JWT_ISSUER`             |          | `relayforge`                   | Expected `iss` claim                               |
| `CORS_ALLOWED_ORIGINS`   | yes      |                                | Comma-separated exact origins, no wildcards        |
| `GRAFANA_ADMIN_USER`     |          | `admin`                        | Grafana admin user                                 |
| `GRAFANA_ADMIN_PASSWORD` | Compose  |                                | Grafana admin password                             |
| `FRONTEND_PORT`, `PROMETHEUS_PORT`, `GRAFANA_PORT` | | `3000`, `9090`, `3001` | Host ports                          |

Frontend (`frontend/.env.local`, or build args in Docker):

| Variable                    | Required | Default      | Description                                   |
| --------------------------- | -------- | ------------ | --------------------------------------------- |
| `NEXT_PUBLIC_API_BASE_URL`  | yes      |              | Backend API base URL as seen by the browser   |
| `NEXT_PUBLIC_APP_NAME`      |          | `RelayForge` | Display name                                  |
| `NEXT_PUBLIC_AUTH_REQUIRED` |          | `false`      | Redirect app routes to `/login` without a session |

Invalid configuration stops startup with a clear message on both sides.

## Testing

```bash
# Backend
cd backend
./mvnw test                      # unit tests (*Test): no Docker needed
./mvnw verify                    # unit + integration tests (*IT, Testcontainers: Docker needed) + package
./mvnw verify -DskipUTs=true     # integration tests only

# Frontend
cd frontend
pnpm lint
pnpm typecheck
pnpm test
pnpm build
```

Integration tests start disposable PostgreSQL 18 and Redis 8 containers. They never use a shared
or production database.

| Test                         | Covers                                                          |
| ---------------------------- | --------------------------------------------------------------- |
| `RelayForgeApplicationIT`    | Context startup, validated properties                           |
| `HealthEndpointIT`           | Health, liveness, readiness, Prometheus, unexposed endpoints    |
| `SecurityAccessIT`           | Public vs protected paths, JWT validation (signature, expiry, issuer), roles, CORS, headers |
| `DatabaseConnectivityIT`     | Hikari pool, PostgreSQL, Flyway baseline, UTC session           |
| `RedisConnectivityIT`        | PING, read/write with TTL                                       |
| `GlobalExceptionHandlerTest` | Problem Details for 400/401/403/404/409/500, no leaked values   |
| `CorrelationIdFilterTest`    | ID generation, reuse, log-injection protection                  |
| `app-shell.test.tsx`         | Shell rendering, navigation, sidebar collapse                   |
| `api-error.test.ts`          | Problem Details → `ApiError` normalization                      |

## API documentation

With the backend on the `dev` profile:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

Both are disabled in `prod`. Conventions: [docs/api/conventions.md](docs/api/conventions.md).

## Development roadmap

| Phase | Scope                                                                                         |
| ----- | --------------------------------------------------------------------------------------------- |
| **1** | **Foundation**: architecture, security defaults, persistence conventions, observability, CI, UI shell |
| 2     | Identity and tenancy: auth (token issuance, refresh), users, organizations, projects, RBAC     |
| 3     | Workflow definitions (versioned) and the execution model (runs, step attempts, state machine) |
| 4     | Scheduler and workers: triggers, `SKIP LOCKED` leasing, retries with backoff, runtime roles    |
| 5     | Notifications, audit log, live execution updates, hardening                                    |

## Contributing conventions

- Commit messages follow Conventional Commits (`feat:`, `fix:`, `docs:` …).
- Never commit `.env` files, credentials or build output; `.gitignore` covers the defaults.
- New architectural decisions get an ADR in `docs/decisions/`.
