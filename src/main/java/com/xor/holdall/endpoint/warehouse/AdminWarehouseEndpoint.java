package com.xor.holdall.endpoint.warehouse;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Pageable;
import org.vaadin.artur.helpers.GridSorter;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Optional;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class AdminWarehouseEndpoint extends AbstractEntityFilterableCrudEndpoint<Warehouse, String> {
    private final FilterableCrudService<Warehouse, String> service;

    public AdminWarehouseEndpoint(WarehouseRepository repository) {
        this.service = FilterableCrudService.createService(repository);
    }

    @Override
    protected FilterableCrudService<Warehouse, String> getService() {
        return service;
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull List<@Nonnull Warehouse> list(String s) {
        return super.list(s);
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull List<@Nonnull Warehouse> listPageable(@Nonnull String s, Pageable pageable) {
        return super.listPageable(s, pageable);
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull List<@Nonnull Warehouse> listPaged(@Nonnull String s, @Nonnull int offset, @Nonnull int limit, @Nonnull List<GridSorter> sortOrder) {
        return super.listPaged(s, offset, limit, sortOrder);
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull long count(@Nonnull String s) {
        return super.count(s);
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull long count(@Nonnull Optional<@Nonnull String> s) {
        return super.count(s);
    }
}
