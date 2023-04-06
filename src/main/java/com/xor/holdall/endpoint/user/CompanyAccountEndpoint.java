package com.xor.holdall.endpoint.user;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.user.customer.company.CompanyAccount;
import com.xor.holdall.data.service.user.CompanyAccountService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Endpoint
public class CompanyAccountEndpoint extends AbstractEntityFilterableCrudEndpoint<CompanyAccount, String> {
    private CompanyAccountService service;

    @Autowired
    public CompanyAccountEndpoint(CompanyAccountService service) {
        this.service = service;
    }

    @Override
    protected CompanyAccountService getService() {
        return service;
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<@Nonnull CompanyAccount> registerAsBusiness(@Nonnull CompanyAccount companyAccount) {
        return OperationResult.ok(this.service.save(companyAccount));
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isGstOrPanUnique(String gstNo, Long id) {
        if (StringUtils.isBlank(gstNo)) {
            return true;
        }
        var user = service.findByGstNo(gstNo);
        return user == null || user.getId().equals(id);
    }
}
