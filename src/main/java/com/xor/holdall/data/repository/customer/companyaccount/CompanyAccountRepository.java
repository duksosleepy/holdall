package com.xor.holdall.data.repository.customer.companyaccount;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.company.CompanyAccount;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyAccountRepository extends GWPagingSortingAndSearchRepo<CompanyAccount, Long> {
    public CompanyAccount findByParentBusinessGstNo(String gstNo);
}
