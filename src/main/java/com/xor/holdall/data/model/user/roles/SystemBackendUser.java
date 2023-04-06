package com.xor.holdall.data.model.user.roles;

import com.xor.groundwork.domain.model.user.role.AppUserRole;

import javax.persistence.Entity;
import java.util.Objects;

@Entity
public class SystemBackendUser extends AppUserRole<Void> {

    public SystemBackendUser() {
    }

    public SystemBackendUser(SystemUserDefaultRoles role) {
        Objects.requireNonNull(role);
        setRole(role.name());
    }

    @Override
    public Void getData() {
        return null;
    }
}
