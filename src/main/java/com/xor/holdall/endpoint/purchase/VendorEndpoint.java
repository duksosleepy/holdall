package com.xor.holdall.endpoint.purchase;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.purchase.VendorRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class VendorEndpoint extends AbstractEntityFilterableCrudEndpoint<Vendor, String> {

    private final VendorRepository vendorRepository;

    public VendorEndpoint(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    @Override
    protected FilterableCrudService<Vendor, String> getService() {
        return FilterableCrudService.createService(vendorRepository);
    }
}
