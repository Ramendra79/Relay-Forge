# ADR 0005: How API, scheduler and worker runtimes will be separated

- **Status:** Accepted (implementation planned for Phase 4)
- **Date:** 2026-11-26

## Context

The API, scheduler and workers have different resource profiles. The API is request/response and
latency-sensitive. The scheduler is a lightweight, timer-driven singleton-like role. Workers are
CPU or IO heavy and scale with backlog. Running them in one process is simplest now (ADR 0001),
but they must be able to run and scale independently later.

## Decision

Keep **one codebase and one artifact**, and select the runtime role through configuration:

```
RELAYFORGE_ROLES=api,scheduler,worker   # default: all roles in one process
RELAYFORGE_ROLES=api                    # HTTP only
RELAYFORGE_ROLES=worker                 # no public HTTP API, only actuator
```

Rules that make this possible, and that apply from Phase 1:

1. **No in-memory coordination between roles.** Roles coordinate only through PostgreSQL (state,
   leases) and optionally Redis (signals). Nothing may assume that the scheduler and a worker share
   a JVM.
2. **Role-specific beans are conditional.** Scheduler and worker components will be activated with
   `@ConditionalOnProperty` on the role, so an `api`-only process never starts polling loops.
3. **Workers are stateless and idempotent.** A step attempt can be retried on any worker. Results
   are committed with the lease token, so a late result from an expired lease is rejected.
4. **Scheduler uniqueness comes from the database.** Several scheduler instances may run; each
   trigger firing is claimed with a row lock or unique constraint, never with a JVM lock.
5. **Deployment:** the same image runs as separate Compose services (or later, separate
   deployments) with different `RELAYFORGE_ROLES` values and resource limits.

## Consequences

- Splitting runtimes is a configuration and deployment change, not a re-architecture.
- Every role shares the same schema, migrations and domain code, so there is no API drift.
- Migrations run once. Only the `api` role (or a dedicated migration job) runs Flyway; other roles
  validate only.
- Shared code must not assume a web context. Worker code cannot rely on request-scoped beans.
