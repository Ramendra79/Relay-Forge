# ADR 0001: Start as a modular monolith

- **Status:** Accepted
- **Date:** 2026-11-26

## Context

RelayForge will eventually run three kinds of workloads: the HTTP API, a scheduler that creates
executions from triggers, and workers that execute workflow steps. These have different scaling
profiles. The team is small, the domain model is still being discovered, and there is no
production traffic yet.

Microservices from day one would add network calls between every bounded context, distributed
transactions or sagas for operations that are simple local transactions today, separate pipelines
and deployment units, and cross-service versioning. All of that would come before the domain
boundaries are proven.

## Decision

Build a single Spring Boot application, organized as a **modular monolith**:

- One deployable (`backend/`), one database, one build.
- Business capabilities live in `com.relayforge.modules.<module>`. Each module has its own
  `api`, `application`, `domain` and `infrastructure` layers.
- Modules interact only through application services or domain events, never through another
  module's repositories or entities.
- Cross-cutting technical concerns live in `com.relayforge.shared` and `com.relayforge.config`
  and contain no business logic.

## Consequences

- Refactoring boundaries is a code change, not a coordinated multi-service migration.
- Use cases that touch several modules can use one ACID transaction where that is correct.
- One artifact to build, test, deploy and observe.
- Boundaries are enforced by convention and review, not by the network. A future phase should add
  automated checks (for example Spring Modulith or ArchUnit tests) before the module count grows.
- Scaling is per process. Separating the scheduler and worker runtimes (ADR 0005) is the planned
  answer, and it does not require splitting the codebase.
