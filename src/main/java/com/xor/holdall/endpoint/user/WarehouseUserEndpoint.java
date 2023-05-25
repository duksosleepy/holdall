package com.xor.holdall.endpoint.user;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.repository.warehouse.WarehouseUserRepository;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.List;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class WarehouseUserEndpoint {

    private final WarehouseUserRepository repository;

    public WarehouseUserEndpoint(WarehouseUserRepository repository) {
        this.repository = repository;
    }

    @Nonnull
    public List<@Nonnull WarehouseUser> getManagersForWarehouse(long warehouseId) {
        return repository.findAllByWarehouseAndRoleIn(warehouseId, List.of(SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER),
                ApprovalStatus.getActiveCompatibleStatus());
    }

    @Nonnull
    public List<@Nonnull WarehouseUser> getAllManagers() {
        return repository.findAllByRoleIn(List.of(SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER),
                ApprovalStatus.getActiveCompatibleStatus());
    }

}
