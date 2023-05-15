package com.xor.holdall.data.repository.salesrefund;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefund;

import java.util.List;

public interface SalesRefundRepository extends GWPagingSortingAndSearchRepo<SalesOrderRefund, Long> {
    public List<SalesOrderRefund> findAllByForOrderId(long id);
}