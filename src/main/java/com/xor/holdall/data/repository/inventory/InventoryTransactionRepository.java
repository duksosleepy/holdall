package com.xor.holdall.data.repository.inventory;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface InventoryTransactionRepository extends GWPagingSortingAndSearchRepo<InventoryTransaction, Long> {

    public InventoryTransaction findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(long productId, InventoryTransactionType type, long referenceId, long warehouseId);

    public InventoryTransaction findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(Long productId, Long referenceId, List<InventoryTransactionType> transactionTypes, long warehouseId);

    public InventoryTransaction findByReferenceIdAndWarehouseId(long referenceId, long warehouseId);


    @Query("select sum(it.quantity) from InventoryTransaction it where it.product.id = (?1) and it.warehouse.id = (?2) and it.transactionType in (?3) and it.approvalStatus in (?4)")
    public Double getTotalTransactionsForProductByWarehouseAndTransactionTypeIn(long productId, long warehouseId, List<InventoryTransactionType> transactionTypes,
                                                                                List<ApprovalStatus> approvalStatuses);

    @Query("select it from InventoryTransaction it where it.warehouse.id = (?1) and it.creationDate between ?2 and ?3 and it.approvalStatus in (?4)")
    public List<InventoryTransaction> getTransactionsByWarehouseBetweenDates(long warehouseId, LocalDate statDate, LocalDate endDate,
                                                                             List<ApprovalStatus> approvalStatuses);
}
