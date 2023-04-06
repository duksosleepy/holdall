package com.xor.holdall.data.repository.salesorder;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import org.springframework.stereotype.Repository;

@Repository
public interface SalesOrderItemRepository extends GWPagingSortingAndSearchRepo<SalesOrderItem, Long> {

}
