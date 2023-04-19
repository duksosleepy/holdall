package com.xor.holdall.data.model.user.roles;

import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.warehouse.RoleWarehouseEmployee;
import com.xor.holdall.data.model.user.roles.warehouse.RoleWarehouseManager;

import java.util.Arrays;
import java.util.List;

public enum SystemUserDefaultRoles {
    ROLE_ADMIN("Admin"),
    ROLE_THIRD_PARTY_COMPANY_ADMIN("TPC Admin"),
    ROLE_EDITOR("Editor"),
    ROLE_CONTRIBUTOR("Contributor"),
    ROLE_VIEWER("Viewer"),
    ROLE_STORE_MANAGER("Store Manager"),
    ROLE_STORE_EMPLOYEE("Store Employee"),
    ROLE_CUSTOMER("Customer");

    public static final String ROLE_PREFIX = "ROLE_";
    public static final String STR_ROLE_ADMIN = ROLE_PREFIX + "ADMIN";
    public static final String STR_ROLE_THIRD_PARTY_COMPANY_ADMIN = ROLE_PREFIX + "THIRD_PARTY_COMPANY_ADMIN";
    public static final String STR_ROLE_EDITOR = ROLE_PREFIX + "EDITOR";
    public static final String STR_ROLE_VIEWER = ROLE_PREFIX + "VIEWER";
    public static final String STR_ROLE_CONTRIBUTOR = ROLE_PREFIX + "CONTRIBUTOR";
    public static final String STR_ROLE_STORE_MANAGER = ROLE_PREFIX + "STORE_MANAGER";
    public static final String STR_ROLE_STORE_EMPLOYEE = ROLE_PREFIX + "STORE_EMPLOYEE";
    public static final String STR_ROLE_CUSTOMER = ROLE_PREFIX + "CUSTOMER";

    private final String stringRepresentation;

    private SystemUserDefaultRoles(String stringRepresentation) {
        this.stringRepresentation = stringRepresentation;
    }

    public static List<SystemUserDefaultRoles> backendRoles() {
        return Arrays.asList(SystemUserDefaultRoles.ROLE_ADMIN, SystemUserDefaultRoles.ROLE_CONTRIBUTOR,
                SystemUserDefaultRoles.ROLE_EDITOR, SystemUserDefaultRoles.ROLE_VIEWER);
    }

    public static List<String> backendRolesAsString() {
        return Arrays.asList(SystemUserDefaultRoles.ROLE_ADMIN.name(), SystemUserDefaultRoles.ROLE_CONTRIBUTOR.name(),
                SystemUserDefaultRoles.ROLE_EDITOR.name(), SystemUserDefaultRoles.ROLE_VIEWER.name());
    }

    public static List<AppUserRole<?>> userBackendRoles() {
        return Arrays.asList(new SystemAdministrator(), new CompanyAdministrator(),
                new SystemBackendUser(SystemUserDefaultRoles.ROLE_CONTRIBUTOR),
                new SystemBackendUser(SystemUserDefaultRoles.ROLE_EDITOR),
                new SystemBackendUser(SystemUserDefaultRoles.ROLE_VIEWER));
    }

    public static List<AppUserRole<?>> userWarehouseRoles() {
        return Arrays.asList(new RoleWarehouseManager(), new RoleWarehouseEmployee());
    }

    public String stringReprsentation() {
        return stringRepresentation;
    }

    @Override
    public String toString() {
        return stringRepresentation;
    }

}