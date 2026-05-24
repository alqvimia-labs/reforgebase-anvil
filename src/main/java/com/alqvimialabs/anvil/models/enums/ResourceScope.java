package com.alqvimialabs.anvil.models.enums;

public enum ResourceScope {
    SYSTEM_WIDE,
    ORG_LEVEL,
    REALM_LEVEL,
    USER_LEVEL,
    NO_ACCESS;

    public boolean hasAccessTo(ResourceScope other) {
        return this.ordinal() <= other.ordinal();
    }

    public boolean hasAccess() {
        return this != NO_ACCESS;
    }
}
