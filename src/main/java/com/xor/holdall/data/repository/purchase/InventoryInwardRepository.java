package com.xor.holdall.data.repository.purchase;


import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.purchase.InventoryInward;
import com.xor.holdall.data.model.purchase.Vendor;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface InventoryInwardRepository extends GWPagingSortingAndSearchRepo<InventoryInward, Long> {
    public long countAllByInwardDateBetweenAndWarehouseIdAndApprovalStatusIn(LocalDate startDate, LocalDate endDate, Long id, List<ApprovalStatus> statuses);

    @Query("select COALESCE(sum(inward.total) ,0) from InventoryInward inward where inward.vendor = ?1 and inward.warehouse in (?2)")
    public double getTotalPurchaseFromVendorByWarehouse(Vendor vendor, List<Warehouse> warehouse);

    public long countAllByVendorAndWarehouseIn(Vendor vendor, List<Warehouse> warehouses);
}
