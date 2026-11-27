/**
 * Reusable Jakarta Bean Validation constraints shared across modules.
 *
 * <p>Conventions: validate request DTOs with {@code @Valid} at the controller boundary; failures are
 * reported as {@code urn:relayforge:problem:validation-failed} with an {@code errors} list. Add custom
 * constraints here only once two or more modules need them; module-specific rules stay in the module.
 */
package com.relayforge.shared.validation;
