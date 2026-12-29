package com.admitflow.security;

/**
 * Standard role codes recognized across AdmitFlow authorization policies.
 */
public final class RoleCode {

    public static final String PLATFORM_ADMIN = "PLATFORM_ADMIN";
    public static final String INSTITUTION_ADMIN = "INSTITUTION_ADMIN";
    public static final String ADMISSION_MANAGER = "ADMISSION_MANAGER";
    public static final String ADMISSION_OFFICER = "ADMISSION_OFFICER";
    public static final String STAFF = "STAFF";
    public static final String VIEWER = "VIEWER";

    private RoleCode() {
    }
}
