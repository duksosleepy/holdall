package com.xor.holdall.data.repository.salesorder.customerpayments;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerPaymentApplyRepository extends GWPagingSortingAndSearchRepo<CustomerPaymentApply, Long> {
}
