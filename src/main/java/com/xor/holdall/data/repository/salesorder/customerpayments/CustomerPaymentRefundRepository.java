package com.xor.holdall.data.repository.salesorder.customerpayments;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerPaymentRefundRepository extends GWPagingSortingAndSearchRepo<CustomerPaymentRefund, Long> {
    List<CustomerPaymentRefund> findAllByOnOrderId(long orderId);
}
