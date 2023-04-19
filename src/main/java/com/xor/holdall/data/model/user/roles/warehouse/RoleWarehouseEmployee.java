package com.xor.holdall.data.model.user.roles.warehouse;

import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;

import javax.persistence.Entity;

@Entity
public class RoleWarehouseEmployee extends AppUserRole<Void> {

    public RoleWarehouseEmployee() {
        setRole(SystemUserDefaultRoles.ROLE_STORE_EMPLOYEE.name());
    }

    @Override
    public Void getData() {
        return null;
    }
}