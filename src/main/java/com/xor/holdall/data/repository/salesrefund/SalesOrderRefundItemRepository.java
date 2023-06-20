package com.xor.holdall.data.repository.salesrefund;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefundItem;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SalesOrderRefundItemRepository extends GWPagingSortingAndSearchRepo<SalesOrderRefundItem, Long> {
    @Query("select coalesce(sum(soRefundItem.quantity), 0) from SalesOrderRefundItem soRefundItem where soRefundItem.soItem.id = ?1")
    public double getTotalRefundedQuantityBySoItemId(long soItemId);
}
