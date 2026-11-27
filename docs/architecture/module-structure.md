# Backend module structure

Every business module lives in `com.relayforge.modules.<module>` and uses this layout. Create a
layer only when it has content; empty packages are not committed.

```
<module>/
├── api/
│   ├── controller/      @RestController classes. HTTP mapping, @Valid, DTO ↔ command mapping.
│   └── dto/             Request/response records. Never expose entities.
├── application/
│   └── service/         Use cases. @Transactional boundaries live here and only here.
├── domain/
│   ├── model/           Entities (extend BaseEntity / TenantScopedEntity), value objects, invariants.
│   ├── event/           Domain events published by this module.
│   └── repository/      Repository interfaces (Spring Data interfaces are acceptable here).
└── infrastructure/
    └── persistence/     Custom queries, JDBC adapters, mappings that are not plain Spring Data.
```

## Dependency rules

```
api ──▶ application ──▶ domain ◀── infrastructure
```

- `api` may depend on `application` and its own `dto`. It must not touch repositories.
- `application` orchestrates the domain and owns transactions.
- `domain` has no dependency on `api`, `application` or Spring MVC.
- Another module is reached through its `application` services or by listening to its domain
  events. Never import another module's `domain.model` or `domain.repository`.
- `shared` contains technical building blocks only. If code has business meaning, it belongs in
  a module.

## Conventions

| Concern       | Convention                                                                   |
| ------------- | ---------------------------------------------------------------------------- |
| URLs          | `ApiPaths.V1 + "/<plural-resource>"`, e.g. `/api/v1/workflows/{id}`          |
| Injection     | Constructor injection only; no field `@Autowired` in production code         |
| Transactions  | `@Transactional` on application service methods; `readOnly = true` for reads |
| Errors        | Throw `ResourceNotFoundException`, `ConflictException` or another `ApiException` subclass |
| Validation    | Bean Validation on request DTOs; domain invariants enforced in the model     |
| Time          | Inject `java.time.Clock`; store `Instant` (UTC)                              |
| Tenancy       | Tenant data extends `TenantScopedEntity`; every query filters by organization |
| Tests         | `*Test` = unit (no Spring/Docker); `*IT` = `@IntegrationTest` with Testcontainers |

## Module status

| Module         | Phase | Status                                            |
| -------------- | ----- | ------------------------------------------------- |
| `system`       | 1     | Implemented (`GET /api/v1/system/status`)         |
| `auth`         | 2     | Placeholder (`package-info.java`)                 |
| `user`         | 2     | Placeholder                                       |
| `organization` | 2     | Placeholder                                       |
| `project`      | 2     | Placeholder                                       |
| `workflow`     | 3     | Placeholder                                       |
| `execution`    | 3     | Placeholder                                       |
| `scheduler`    | 4     | Placeholder                                       |
| `worker`       | 4     | Placeholder                                       |
| `notification` | 5     | Placeholder                                       |
| `audit`        | 5     | Placeholder                                       |
