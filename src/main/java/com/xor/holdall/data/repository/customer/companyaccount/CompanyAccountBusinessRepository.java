package com.xor.holdall.data.repository.customer.companyaccount;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.business.CompanyAccountBusiness;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyAccountBusinessRepository extends GWPagingSortingAndSearchRepo<CompanyAccountBusiness, Long> {
    public CompanyAccountBusiness findByGstNo(String gstNo);
}
