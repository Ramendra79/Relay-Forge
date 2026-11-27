package com.relayforge.shared.persistence;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

/**
 * Base class for data owned by an organization (the tenant).
 *
 * <p>Tenant isolation convention: every tenant-owned table has a non-null, immutable
 * {@code organization_id uuid} column, indexed as the leading column of its lookup indexes. Every
 * query on tenant data filters by the caller's organization; a record in another organization is
 * reported as "not found", never "forbidden", so its existence is not revealed.
 * See {@code docs/architecture/database-conventions.md}.
 */
@MappedSuperclass
public abstract class TenantScopedEntity extends BaseEntity {

    @Column(name = "organization_id", nullable = false, updatable = false)
    private UUID organizationId;

    /** Required by JPA. */
    protected TenantScopedEntity() {
    }

    protected TenantScopedEntity(UUID organizationId) {
        this.organizationId = Objects.requireNonNull(organizationId, "organizationId");
    }

    public UUID getOrganizationId() {
        return organizationId;
    }
}
