package com.xor.holdall.data.repository.salespackage;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SalesOrderPackageItemRepository extends GWPagingSortingAndSearchRepo<SalesOrderPackageItem, Long> {
    @Query("select coalesce(sum(soPackageItem.quantity), 0) from SalesOrderPackageItem soPackageItem where soPackageItem.soItem.id = ?1 and soPackageItem.orderPackage.status in ?2")
    public double getTotalPackagedQuantityBySoItemId(long soItemId, List<SalesOrderPackageStatus> status);
}
