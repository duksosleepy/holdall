package com.xor.holdall.data.repository.inventory;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InventoryRequestRepository extends GWPagingSortingAndSearchRepo<InventoryRequest, Long> {
//    public Page<InventoryRequest> findAllByApprovalStatusIn(List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByInventoryRequestNoContainsAndApprovalStatusIn(String requestNo, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByFromWarehouseIdAndApprovalStatusIn(long fromWarehouseId, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByToManagerIdAndApprovalStatusIn(long warehouseManagerId, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByInventoryRequestNoContainsAndFromWarehouseIdAndApprovalStatusIn(String requestNo, long fromWarehouseId, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByInventoryRequestNoContainsAndToManagerIdAndApprovalStatusIn(String requestNo, long warehouseManagerId, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByFromWarehouseIdAndToManagerIdAndApprovalStatusIn(long fromWarehouseId, long warehouseManagerId, List<ApprovalStatus> approvalStatuses, Pageable page);
//    public Page<InventoryRequest> findAllByInventoryRequestNoContainsAndFromWarehouseIdAndToManagerIdAndApprovalStatusIn(String requestNo, long fromWarehouseId, long warehouseManagerId, List<ApprovalStatus> approvalStatuses, Pageable page);
//
//    public int countByApprovalStatusIn(List<ApprovalStatus> approvalStatuses);
//    public int countByInventoryRequestNoContainsAndApprovalStatusIn(String requestNo, List<ApprovalStatus> approvalStatuses);
//    public int countByFromWarehouseIdAndApprovalStatusIn(long fromWarehouseId, List<ApprovalStatus> approvalStatuses);
//    public int countByToManagerIdAndApprovalStatusIn(long warehouseManagerId, List<ApprovalStatus> approvalStatuses);
//    public int countByInventoryRequestNoContainsAndFromWarehouseIdAndApprovalStatusIn(String requestNo, long fromWarehouseId, List<ApprovalStatus> approvalStatuses);
//    public int countByInventoryRequestNoContainsAndToManagerIdAndApprovalStatusIn(String requestNo, long warehouseManagerId, List<ApprovalStatus> approvalStatuses);
//    public int countByFromWarehouseIdAndToManagerIdAndApprovalStatusIn(long fromWarehouseId, long warehouseManagerId, List<ApprovalStatus> approvalStatuses);
//    public int countByInventoryRequestNoContainsAndFromWarehouseIdAndToManagerIdAndApprovalStatusIn(String requestNo, long fromWarehouseId, long warehouseManagerId, List<ApprovalStatus> approvalStatuses);
}
