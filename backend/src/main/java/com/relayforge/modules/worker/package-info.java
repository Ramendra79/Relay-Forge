/**
 * <b>Worker module (planned, Phase 4).</b>
 *
 * <p>Worker registration, heartbeats, job leasing and step execution. Workers claim jobs from
 * PostgreSQL with leases ({@code SELECT ... FOR UPDATE SKIP LOCKED}); Redis only signals that work
 * is available (ADR 0003, ADR 0005).
 */
package com.relayforge.modules.worker;
