# Architecture overview

## System context

```
             Browser
                │  HTTPS (bearer JWT)
                ▼
   ┌──────────────────────────┐        ┌─────────────────────────────┐
   │ frontend (Next.js 16)    │        │ backend (Spring Boot 4)     │
   │ App Router, TanStack     │──API──▶│ :8080  /api/v1/**           │
   │ Query, Zustand           │  CORS  │ :8081  /actuator/** (mgmt)  │
   └──────────────────────────┘        └──────┬───────────────┬──────┘
                                              │ JDBC (Hikari) │ Lettuce
                                              ▼               ▼
                                       ┌────────────┐   ┌───────────┐
                                       │ PostgreSQL │   │   Redis   │
                                       │ source of  │   │ cache and │
                                       │ truth      │   │ signals   │
                                       └────────────┘   └───────────┘
                                              ▲
                     Prometheus ── scrapes :8081/actuator/prometheus ── Grafana
```

- The browser calls the backend **directly** at `NEXT_PUBLIC_API_BASE_URL`. The backend allows only
  the origins in `CORS_ALLOWED_ORIGINS`.
- The Next.js server renders the shell and serves static assets. It does not proxy API calls and
  holds no secrets.

## Backend

Modular monolith (ADR 0001), package root `com.relayforge`:

| Package             | Responsibility                                                              |
| ------------------- | --------------------------------------------------------------------------- |
| `config`            | Spring configuration: security, CORS, OpenAPI, JPA auditing, filters, typed and validated properties |
| `shared.exception`  | `ApiException` hierarchy and `GlobalExceptionHandler` (RFC 9457)           |
| `shared.response`   | `ApiResponse` / `PageResponse` envelopes                                    |
| `shared.security`   | Public endpoint list, Problem Details entry point / access-denied handler  |
| `shared.persistence`| `BaseEntity`, `TenantScopedEntity`                                          |
| `shared.web`        | `ApiPaths`, correlation-ID and access-log filters                          |
| `modules.*`         | Business modules (see `module-structure.md`); only `system` is implemented |

### Request pipeline

1. `CorrelationIdFilter` (highest precedence) sets `X-Correlation-Id` in the MDC and response.
2. `RequestLoggingFilter` logs method, path, status and duration. It never logs query strings,
   headers or bodies.
3. Spring Security: CORS → bearer token authentication → authorization (deny by default).
4. Spring MVC controller → application service (transaction boundary) → repository.
5. Any exception → `GlobalExceptionHandler` → `application/problem+json`.

### Security model (Phase 1)

- Stateless. No sessions, cookies, form login or HTTP basic. CSRF is disabled because no cookies
  are used.
- Every request needs a valid HS256 JWT (`JWT_SECRET`, issuer `JWT_ISSUER`, 30 s clock skew),
  except the paths in `PublicEndpoints`.
- The `roles` claim maps to `ROLE_*` authorities. `@EnableMethodSecurity` enables `@PreAuthorize`.
- Token issuance is out of scope until the auth module (Phase 2).
- Security headers: `X-Content-Type-Options`, `X-Frame-Options: DENY`, `Referrer-Policy: no-referrer`,
  and HSTS on HTTPS.

### Configuration

- `application.yml` holds secure defaults. `application-dev.yml` loosens them for local work
  (Swagger, health details, `.env` import). `application-prod.yml` moves actuator to port 8081.
  `application-test.yml` contains non-secret fixtures for automated tests.
- `RelayForgeProperties` is validated at startup. The application refuses to start when
  `JWT_SECRET` is missing, shorter than 32 characters or a `change-me` placeholder, or when
  CORS origins are missing or contain wildcards.

### Observability

- Logs: human-readable in `dev`/`test`, ECS JSON otherwise (`logback-spring.xml`). Every line
  carries `correlationId`.
- Health: `/actuator/health`, `/actuator/health/liveness` (process), `/actuator/health/readiness`
  (`db` and `redis`). Details are hidden outside `dev`.
- Metrics: `/actuator/prometheus`, tagged `application=relayforge-backend`, with HTTP latency
  histograms. Grafana ships a provisioned "RelayForge Backend" dashboard.

## Frontend

Next.js App Router with a feature-based layout:

| Path                    | Responsibility                                                       |
| ----------------------- | -------------------------------------------------------------------- |
| `src/app`               | Routes only (thin pages), layouts, error/loading/not-found boundaries |
| `src/app/providers`     | Theme (next-themes) and TanStack Query providers                     |
| `src/components/ui`     | shadcn/ui primitives (Button, Card, Badge, Skeleton)                 |
| `src/components/common` | Loading, empty and error states; page header                          |
| `src/components/layout` | App shell: collapsible sidebar, top navigation, theme toggle         |
| `src/features/*`        | Feature-owned API functions, hooks, components, schemas, types        |
| `src/services/api`      | Axios client and the `ApiError` normalization of Problem Details      |
| `src/stores`            | Zustand stores (in-memory auth token, persisted UI preferences)      |
| `src/config`            | Zod-validated environment, navigation                                 |

The React Router, `App.tsx` and `main.tsx` entries in the original brief are replaced by the App
Router file conventions: `layout.tsx` is the application root, and every route is code-split
automatically.

## Deployment topology (Docker Compose)

- `data` network: PostgreSQL, Redis, backend. Internal-only in the production override.
- `app` network: backend, frontend, Prometheus, Grafana.
- Profiles: none (PostgreSQL and Redis only), `app` (backend and frontend), `monitoring`
  (Prometheus and Grafana).
- In local mode, PostgreSQL, Redis, actuator, Prometheus and Grafana bind to `127.0.0.1` only. The
  production override removes the PostgreSQL, Redis and actuator port mappings entirely.
