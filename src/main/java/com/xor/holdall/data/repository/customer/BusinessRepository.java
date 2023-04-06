package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.business.Business;
import org.springframework.stereotype.Repository;

@Repository
public interface BusinessRepository extends GWPagingSortingAndSearchRepo<Business, Long> {

    public Business findByBusinessAdminId(Long id);

    public Business findByGstNo(String gstNo);

}
