package com.yahabibi.domain.shared.valueobject;

public enum AuditStatus {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    private final String value;

    AuditStatus(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static AuditStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            return PENDING;
        }
        for (AuditStatus status : values()) {
            if (status.value.equalsIgnoreCase(value) || status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown audit status: " + value);
    }
}
