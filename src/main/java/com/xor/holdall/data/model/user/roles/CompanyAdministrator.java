package com.xor.holdall.data.model.user.roles;

import com.xor.groundwork.domain.model.user.role.AppUserRole;

import javax.persistence.Entity;
import java.util.Objects;

@Entity
public class CompanyAdministrator extends AppUserRole<Void> {

    public CompanyAdministrator() {
        Objects.requireNonNull(SystemUserDefaultRoles.ROLE_THIRD_PARTY_COMPANY_ADMIN.name());
        setRole(SystemUserDefaultRoles.ROLE_THIRD_PARTY_COMPANY_ADMIN.name());
    }

    @Override
    public Void getData() {
        return null;
    }

}
