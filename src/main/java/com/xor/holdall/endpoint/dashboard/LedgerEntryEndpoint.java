package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.dashboard.LedgerEntry;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.dashboard.LedgerEntryRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
        SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN })
public class LedgerEntryEndpoint extends AbstractEntityFilterableCrudEndpoint<LedgerEntry, String> {
    private final FilterableCrudService<LedgerEntry, String> service;
    private final LedgerEntryRepository _repo;
    private final SalesOrderService soService;

    public LedgerEntryEndpoint(LedgerEntryRepository repo, SalesOrderService soService) {
        this.service = FilterableCrudService.createService(repo);
        _repo = repo;
        this.soService = soService;
    }

    @Override
    protected FilterableCrudService<LedgerEntry, String> getService() {
        return service;
    }

    @Override
    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN })
    public @Nonnull OperationResult<@Nonnull LedgerEntry> update(@Nonnull LedgerEntry entity) {
        return super.update(entity);
    }

    @Nonnull
    public Double getTotalOutStanding() {
        Double totalAmountReceivedTillDate = _repo.getTotalAmountTillDate();
        if (Objects.isNull(totalAmountReceivedTillDate)) {
            totalAmountReceivedTillDate = 0d;
        }

        var totalCompanySales = soService.getTotalSalesTillDateCompanyAccount() + soService.getTotalDiscountTillDate();
        return totalCompanySales - totalAmountReceivedTillDate;
    }

    @Nonnull
    public Double getTotalReceivedTillDate() {
        Double totalAmountReceivedTillDate = _repo.getTotalAmountTillDate();
        return Objects.nonNull(totalAmountReceivedTillDate) ? totalAmountReceivedTillDate : 0d;
    }

    @Nonnull
    public Double getTotalCompanySale() {
        return soService.getTotalDiscountTillDate();
    }

    @Nonnull
    public Double getTotalCompanyAccountSale() {
        return soService.getTotalSalesTillDateCompanyAccount();
    }
}
