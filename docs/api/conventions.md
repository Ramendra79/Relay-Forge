# API conventions

## Basics

- Base path: `/api/v1`. Breaking changes require a new version prefix.
- JSON only (`application/json`). Errors use `application/problem+json`.
- Stateless authentication: `Authorization: Bearer <JWT>` on every protected request.
- Timestamps are ISO-8601 in UTC, e.g. `2026-11-26T10:15:30.123Z`. IDs are UUID strings.
- Send `X-Correlation-Id` (8–64 chars of `[A-Za-z0-9._-]`) to trace a request; the server
  generates one otherwise and always echoes it back.

## Resource naming

- Plural nouns: `/api/v1/workflows`, `/api/v1/workflows/{workflowId}/versions`.
- Actions that are not CRUD use a sub-resource verb: `POST /api/v1/executions/{id}/cancel`.

## Status codes

| Code | When                                                                |
| ---- | ------------------------------------------------------------------- |
| 200  | Successful read or update returning a body                          |
| 201  | Resource created (with `Location` header)                           |
| 202  | Asynchronous work accepted (e.g. execution started)                 |
| 204  | Success without body (e.g. delete)                                  |
| 400  | Malformed request or validation failure                             |
| 401  | Missing, invalid or expired token                                   |
| 403  | Authenticated but not permitted                                     |
| 404  | Not found, or belongs to another organization                       |
| 409  | Conflict with the current state (duplicate, stale `version`)        |
| 415  | Unsupported media type                                              |
| 500  | Unexpected server error (details only in server logs)               |

## Successful responses

Single resource:

```json
{ "data": { "id": "0193…", "name": "Nightly export" } }
```

Collection (always paginated):

```json
{
  "data": [{ "id": "0193…" }],
  "page": { "number": 0, "size": 20, "totalElements": 42, "totalPages": 3, "hasNext": true, "hasPrevious": false }
}
```

Pagination parameters: `?page=0&size=20&sort=createdAt,desc`. Pages are zero-based. The default
size is 20 and the maximum is 100; larger values are capped.

## Errors (RFC 9457)

```json
{
  "type": "urn:relayforge:problem:validation-failed",
  "title": "Validation failed",
  "status": 400,
  "detail": "The request contains invalid values.",
  "instance": "/api/v1/workflows",
  "correlationId": "3f6c2a8e-6d1b-4f7e-9a51-2a8b0c7d9e10",
  "timestamp": "2026-11-26T10:15:30.123Z",
  "errors": [{ "field": "name", "message": "must not be blank" }]
}
```

| `type`                                    | Status |
| ----------------------------------------- | ------ |
| `urn:relayforge:problem:validation-failed`| 400    |
| `urn:relayforge:problem:unauthorized`     | 401    |
| `urn:relayforge:problem:forbidden`        | 403    |
| `urn:relayforge:problem:resource-not-found` | 404  |
| `urn:relayforge:problem:conflict`         | 409    |
| `urn:relayforge:problem:internal-error`   | 500    |
| `about:blank`                             | Other framework errors (405, 406, 415, …) |

Clients should branch on `type`, not on `title` or `detail`. Rejected input values are never
echoed in `errors`.

## Interactive documentation

With the `dev` profile:

- Swagger UI: <http://localhost:8080/swagger-ui.html>
- OpenAPI JSON: <http://localhost:8080/v3/api-docs>

Both are disabled, and not publicly routable, in every other profile.

## Phase 1 endpoints

| Method | Path                          | Auth    | Purpose                               |
| ------ | ----------------------------- | ------- | ------------------------------------- |
| GET    | `/api/v1/system/status`       | Public  | Backend reachability for the frontend |
| GET    | `/actuator/health`            | Public  | Aggregate health                      |
| GET    | `/actuator/health/liveness`   | Public  | Liveness probe                        |
| GET    | `/actuator/health/readiness`  | Public  | Readiness probe (PostgreSQL, Redis)   |
| GET    | `/actuator/info`              | Public  | Build information                     |
| GET    | `/actuator/prometheus`        | Public* | Prometheus metrics                    |

\* Actuator runs on management port 8081 in production. That port is reachable only inside the
private network.
