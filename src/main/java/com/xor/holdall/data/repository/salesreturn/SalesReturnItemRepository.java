package com.xor.holdall.data.repository.salesreturn;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesreturn.SalesReturnItem;
import org.springframework.data.jpa.repository.Query;

public interface SalesReturnItemRepository extends GWPagingSortingAndSearchRepo<SalesReturnItem, Long> {
    @Query("select coalesce(sum(soReturnItem.quantity), 0) from SalesReturnItem soReturnItem where soReturnItem.soItem.id = ?1")
    public double getTotalReturnedQuantityBySoItemId(long soItemId);
}
