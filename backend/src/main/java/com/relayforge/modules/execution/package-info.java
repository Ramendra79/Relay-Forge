/**
 * <b>Execution module (planned, Phase 3).</b>
 *
 * <p>Workflow runs and step attempts, with their state transitions. PostgreSQL is the durable
 * source of truth for execution state (ADR 0002); Redis is never authoritative (ADR 0003).
 */
package com.relayforge.modules.execution;
