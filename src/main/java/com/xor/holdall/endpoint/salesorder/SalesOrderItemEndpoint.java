package com.xor.holdall.endpoint.salesorder;

import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR })
public class SalesOrderItemEndpoint {
    private final SalesOrderItemRepository repo;

    public SalesOrderItemEndpoint(SalesOrderItemRepository repo) {
        this.repo = repo;
    }

    @Nullable
    public SalesOrderItem getSoItemDetails(@Nonnull Long id) {
        return repo.findById(id).orElse(null);
    }
}
