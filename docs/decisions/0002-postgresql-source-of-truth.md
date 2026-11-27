# ADR 0002: PostgreSQL is the durable source of truth

- **Status:** Accepted
- **Date:** 2026-11-26

## Context

A workflow orchestrator must not lose or duplicate work when processes crash, restart or are
redeployed. Workflow definitions, executions, step attempts, schedules, leases and audit records
need durable storage with transactional state changes and strong consistency.

## Decision

PostgreSQL holds all durable state. A change is committed only when its database transaction
commits.

- **Schema ownership:** Flyway migrations in `backend/src/main/resources/db/migration` are the only
  way the schema changes. Hibernate runs with `ddl-auto: validate`.
- **Transactions:** state transitions (for example `PENDING → RUNNING`) are explicit, single
  transactions in application services, guarded by optimistic locking (`version` column) or row
  locks.
- **Work distribution (future):** workers will claim jobs with `SELECT … FOR UPDATE SKIP LOCKED`
  and time-limited leases stored in PostgreSQL. This gives at-least-once execution without an
  external broker.
- **Conventions:** UUIDv7 keys, `timestamptz` in UTC, `organization_id` on tenant data (see
  `docs/architecture/database-conventions.md`).

## Consequences

- Recovery is straightforward: after a crash, the database says exactly what was in progress, and
  expired leases can be reclaimed.
- One system to back up, restore and reason about for correctness.
- PostgreSQL throughput becomes the ceiling for job dispatch. That is acceptable for the expected
  scale of the next phases. Indexing, partitioning of execution history and connection pooling
  are the first levers, before introducing a message broker (ADR 0004).
