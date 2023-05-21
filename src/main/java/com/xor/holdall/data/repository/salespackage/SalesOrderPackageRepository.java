package com.xor.holdall.data.repository.salespackage;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;

import java.util.List;

public interface SalesOrderPackageRepository extends GWPagingSortingAndSearchRepo<SalesOrderPackage, Long> {
    public List<SalesOrderPackage> findAllByShippingDetailsIsNull();

    public List<SalesOrderPackage> findAllByStatusIn(List<SalesOrderPackageStatus> status);

    public List<SalesOrderPackage> findAllByForOrderId(long salesOrderId);

    public long countAllByWarehouseId(long id);
}