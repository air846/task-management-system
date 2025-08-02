package com.taskmanager.enums;

public enum UserRole {
    ADMIN("管理员"),
    MANAGER("项目经理"),
    USER("普通用户");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
