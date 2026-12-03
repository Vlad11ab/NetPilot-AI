package com.netpilot.api.targets.constants;

public final class TargetConstants {

    private TargetConstants() {
    }

    public static final String TARGET_NOT_FOUND = "Target cannot be found";
    public static final String DEVICE_TARGET_NOT_ALLOWED = "Device targets must be created via /api/v1/devices";
    public static final String TARGET_SLUG_ALREADY_EXISTS = "Target slug already exists";
    public static final String PAGE_SIZE_EXCEEDED = "Page size must not exceed 100";
}