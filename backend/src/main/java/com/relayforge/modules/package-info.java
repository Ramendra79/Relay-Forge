/**
 * Business modules of the RelayForge modular monolith.
 *
 * <p>Each module owns its data and exposes behavior only through its {@code application} services.
 * Internal layout (create a layer only when it has real content):
 *
 * <pre>
 * module/
 * ├── api/             controller/ (REST, DTO mapping), dto/ (request/response records)
 * ├── application/     service/ (use cases, transaction boundaries)
 * ├── domain/          model/ (entities, value objects), event/, repository/ (ports)
 * └── infrastructure/  persistence/ (JPA adapters), other technical adapters
 * </pre>
 *
 * <p>Dependency rules: {@code api -> application -> domain <- infrastructure}. Modules call each other
 * through application services or domain events, never through another module's repositories or
 * entities. See {@code docs/architecture/module-structure.md}.
 */
package com.relayforge.modules;
