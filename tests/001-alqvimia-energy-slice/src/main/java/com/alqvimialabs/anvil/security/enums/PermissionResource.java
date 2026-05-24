package com.alqvimialabs.anvil.security.enums;

public enum PermissionResource {
    USER("user"),
    ORG("org"),
    PROJECT("project"),
    ENERGY("energy");

    private final String value;

    PermissionResource(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
