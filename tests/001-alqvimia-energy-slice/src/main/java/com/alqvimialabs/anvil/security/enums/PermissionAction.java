package com.alqvimialabs.anvil.security.enums;

public enum PermissionAction {
    READ("read"),
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    DEACTIVATE("deactivate");

    private final String value;

    PermissionAction(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
