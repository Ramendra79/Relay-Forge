# ADR 0003: Redis is for caching and signaling, not durable workflow state

- **Status:** Accepted
- **Date:** 2026-11-26

## Context

Some needs are latency-sensitive but do not require durability:

- caching read-mostly data (resolved definitions, permission lookups);
- telling idle workers that new work exists, so they do not poll the database constantly;
- short-lived coordination such as rate limits or idempotency windows.

Redis does these well. Its persistence modes (RDB snapshots, AOF) can lose recent writes on
failure, and it has no relational integrity, so it is a poor place for the authoritative state of
an execution.

## Decision

Redis is used only for data that can be rebuilt from PostgreSQL or safely lost:

- **Allowed:** caches with TTLs, pub/sub or stream notifications ("work available"),
  rate-limit counters, short-lived locks that only *optimize* behavior.
- **Not allowed:** execution status, job queues that are the only record of pending work,
  retry counters, leases that guarantee correctness, or anything that must survive a Redis flush.

Every Redis-backed feature must keep working, possibly more slowly, if Redis is empty or briefly
unavailable. Correctness-critical coordination always goes through PostgreSQL (ADR 0002).

## Consequences

- Redis can be restarted, flushed or replaced without data loss.
- Workers keep a slow database poll as a fallback for missed signals.
- Readiness includes Redis so traffic is not routed to an instance that cannot reach it.
  A later phase may downgrade Redis to a non-blocking health contributor once fallbacks exist.
- Keys are namespaced `relayforge:<module>:<purpose>:<id>` and always carry a TTL unless
  documented otherwise.
