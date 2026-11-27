# ADR 0004: Defer distributed messaging (Kafka, RabbitMQ, …)

- **Status:** Accepted
- **Date:** 2026-11-26

## Context

Orchestration platforms often use a message broker for job dispatch and event fan-out. A broker
adds an always-on cluster to operate, a second durable store that must stay consistent with
PostgreSQL (dual-write or outbox), and delivery semantics that application code must handle.

RelayForge has no measured throughput requirement that PostgreSQL plus Redis signaling cannot meet
(ADR 0002, ADR 0003).

## Decision

Do not introduce Kafka, RabbitMQ or another broker in Phase 1, or in later phases until a concrete
trigger is met:

- job dispatch throughput or latency demonstrably exceeds what `SKIP LOCKED` leasing provides after
  tuning; or
- external systems need to consume a durable RelayForge event stream; or
- cross-region or multi-cluster delivery is required.

To keep the option cheap:

- Modules communicate through domain events published in-process.
- When events must leave the process, use the **transactional outbox** pattern: events are written
  in the same PostgreSQL transaction as the state change, then relayed. A broker can later replace
  the relay without changing producers.

## Consequences

- One less distributed system to run, secure and monitor.
- Event-driven boundaries still exist in code, so a broker can be added later.
- Database load from dispatch must be monitored; the Grafana dashboard tracks pool usage from day one.
