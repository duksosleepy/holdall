package com.xor.holdall.data.repository.salesrefund;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesrefund.SalesRefund;

import java.util.List;

public interface SalesRefundRepository extends GWPagingSortingAndSearchRepo<SalesRefund, Long> {
    public List<SalesRefund> findAllByForOrderId(long id);
}
