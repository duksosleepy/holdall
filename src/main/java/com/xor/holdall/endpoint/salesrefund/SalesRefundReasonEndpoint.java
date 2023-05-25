package com.xor.holdall.endpoint.salesrefund;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.salesrefund.SalesRefundReason;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.salesrefund.SalesRefundReasonRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.RolesAllowed;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class SalesRefundReasonEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesRefundReason, String> {

    private final SalesRefundReasonRepository repository;

    public SalesRefundReasonEndpoint(SalesRefundReasonRepository repository) {
        this.repository = repository;
    }

    @Override
    protected FilterableCrudService<SalesRefundReason, String> getService() {
        return FilterableCrudService.createService(repository);
    }
}
