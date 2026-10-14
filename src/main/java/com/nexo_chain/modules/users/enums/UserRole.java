package com.nexo_chain.modules.users.enums;

public enum UserRole {
    SUPER_ADMIN("Platform Admin", "Full platform access. No company required."),
    ADMIN("Company Admin", "Manages own company. Company required."),
    MANAGER("Manager", "Manages operations. Company required."),
    OPERATOR("Operator", "Records operations. Company required.");

    private final String displayName;
    private final String description;

    UserRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
