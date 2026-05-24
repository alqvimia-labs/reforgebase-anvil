package com.alqvimialabs.anvil.models.enums;

/**
 * Represents the lifecycle state of an entity.
 * Used for soft-delete pattern (DISABLED instead of physical delete).
 */
public enum State {
    ACTIVE,
    PENDING,
    DISABLED
}
