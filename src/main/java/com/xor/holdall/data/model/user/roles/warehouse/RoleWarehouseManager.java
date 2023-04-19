package com.xor.holdall.data.model.user.roles.warehouse;

import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;

import javax.persistence.Entity;

@Entity
public class RoleWarehouseManager extends AppUserRole<Void> {

    public RoleWarehouseManager() {
        setRole(SystemUserDefaultRoles.ROLE_STORE_MANAGER.name());
    }

    @Override
    public Void getData() {
        return null;
    }
}