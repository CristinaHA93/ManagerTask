package com.example.managertask.model;

public enum Role {
    ADMIN("Administrator"),
    MANAGER("Project Manager"),
    DEVELOPER("Developer"),
    USER("User");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
