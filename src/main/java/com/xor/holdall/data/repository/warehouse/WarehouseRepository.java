package com.xor.holdall.data.repository.warehouse;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.warehouse.Warehouse;

import java.util.List;

public interface WarehouseRepository extends GWPagingSortingAndSearchRepo<Warehouse, Long> {
    public List<Warehouse> findAllByDefaultForFrontendAndApprovalStatusIn(boolean frontendDefault, List<ApprovalStatus> statuses);

    public List<Warehouse> findAllByShowOnFrontendAndApprovalStatusIn(boolean show, List<ApprovalStatus> statuses);
}