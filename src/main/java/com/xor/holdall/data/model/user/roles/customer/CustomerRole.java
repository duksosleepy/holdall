package com.xor.holdall.data.model.user.roles.customer;

import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;

import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import java.util.Objects;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class CustomerRole extends AppUserRole<Void> {

    public CustomerRole() {
        Objects.requireNonNull(SystemUserDefaultRoles.ROLE_CUSTOMER.name());
        setRole(SystemUserDefaultRoles.ROLE_CUSTOMER.name());
    }

    @Override
    public Void getData() {
        return null;
    }
}
