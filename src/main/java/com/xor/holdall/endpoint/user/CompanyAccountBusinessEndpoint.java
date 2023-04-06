package com.xor.holdall.endpoint.user;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.user.customer.business.CompanyAccountBusiness;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.companyaccount.CompanyAccountBusinessRepository;
import com.xor.holdall.data.service.user.gstapiresponse.GSTAPIResponse;
import com.xor.holdall.data.service.user.gstapiresponse.GSTAPITaxpayerInfo;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.restdataoperations.RestDataOperationsHelper;
import com.xor.holdall.utils.AppConstants;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class CompanyAccountBusinessEndpoint
        extends AbstractEntityFilterableCrudEndpoint<CompanyAccountBusiness, String> {
    private final CompanyAccountBusinessRepository businessRepo;

    public CompanyAccountBusinessEndpoint(CompanyAccountBusinessRepository businessRepo) {
        this.businessRepo = businessRepo;
    }

    @Override
    protected FilterableCrudService<CompanyAccountBusiness, String> getService() {
        return FilterableCrudService.createService(this.businessRepo);
    }

    @Nonnull
    public OperationResult<@Nonnull CompanyAccountBusiness> findBusinessByGSTNo(@Nonnull String gstNo) {
        CompanyAccountBusiness business = this.businessRepo.findByGstNo(gstNo);

        if (business == null) {
            business = this.findBusiness(gstNo);
        }

        return business != null ? OperationResult.ok(business) : OperationResult.error("GST not found");
    }

    @Nonnull
    public OperationResult<@Nonnull CompanyAccountBusiness> createCompanyAccountBusiness(
            @Nonnull CompanyAccountBusiness business) {
        if (Objects.nonNull(business)) {
            CompanyAccountBusiness save = businessRepo.save(business);
            return OperationResult.ok(save);
        }

        return null;
    }

    public CompanyAccountBusiness findBusiness(@Nonnull String gstNo) {
        String gstApiEndpoint = AppConstants.GST_API_ENDPOINT + gstNo;
        GSTAPIResponse response = RestDataOperationsHelper.createDefault().getData(gstApiEndpoint,
                GSTAPIResponse.class);

        if (!response.getError()) {
            GSTAPITaxpayerInfo taxpayerInfo = response.getTaxpayerInfo();
            return taxpayerInfo.convertToCompanyAccountBusiness();
        } else {
            return null;
        }
    }
}
