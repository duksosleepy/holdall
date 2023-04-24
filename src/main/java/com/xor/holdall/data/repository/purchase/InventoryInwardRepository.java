package com.xor.holdall.data.repository.purchase;


import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.purchase.InventoryInward;

import java.time.LocalDate;
import java.util.List;

public interface InventoryInwardRepository extends GWPagingSortingAndSearchRepo<InventoryInward, Long> {
    public long countAllByInwardDateBetweenAndWarehouseIdAndApprovalStatusIn(LocalDate startDate, LocalDate endDate, Long id, List<ApprovalStatus> statuses);
}
