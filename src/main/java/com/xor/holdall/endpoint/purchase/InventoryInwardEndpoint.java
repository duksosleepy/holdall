package com.xor.holdall.endpoint.purchase;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.purchase.InventoryInward;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.purchase.InventoryInwardService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InventoryInwardEndpoint extends AbstractEntityFilterableCrudEndpoint<InventoryInward, String> {

    private final InventoryInwardService service;

    public InventoryInwardEndpoint(InventoryInwardService service) {
        this.service = service;
    }

    @Override
    protected FilterableCrudService<InventoryInward, String> getService() {
        return this.service;
    }
}
