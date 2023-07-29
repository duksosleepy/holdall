package com.xor.holdall.data.repository.inventory;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface InventoryTransactionRepository extends GWPagingSortingAndSearchRepo<InventoryTransaction, Long> {

    public InventoryTransaction findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(long productId, InventoryTransactionType type, long referenceId, long warehouseId);

    public InventoryTransaction findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(Long productId, Long referenceId, List<InventoryTransactionType> transactionTypes, long warehouseId);

    public InventoryTransaction findByReferenceIdAndWarehouseId(long referenceId, long warehouseId);


    @Query("select COALESCE(sum(it.quantity),0) from InventoryTransaction it where it.product.id = (?1) and it.warehouse.id = (?2) and it.transactionType in (?3) and it.approvalStatus in (?4)")
    public double getTotalTransactionsForProductByWarehouseAndTransactionTypeIn(long productId, long warehouseId, List<InventoryTransactionType> transactionTypes,
                                                                                List<ApprovalStatus> approvalStatuses);

    @Query("select COALESCE(sum(it.quantity),0) from InventoryTransaction it where it.product.id = (?1) and it.warehouse.id = (?2) and it.transactionType in (?3) and it.creationDate between ?4 and ?5 and it.approvalStatus in (?6)")
    public double getTotalQuantityForProductByWarehouseAndTransactionTypeInAndDate(long productId, long warehouseId, List<InventoryTransactionType> transactionTypes,
                                                                                   LocalDateTime statDate, LocalDateTime endDate,
                                                                                   List<ApprovalStatus> approvalStatuses);

    @Query("select it from InventoryTransaction it where it.warehouse.id = (?1) and it.creationDate between ?2 and ?3 and it.approvalStatus in (?4)")
    public List<InventoryTransaction> getTransactionsByWarehouseBetweenDates(long warehouseId, LocalDateTime statDate, LocalDateTime endDate,
                                                                             List<ApprovalStatus> approvalStatuses);

    public List<InventoryTransaction> findByProductInAndTransactionTypeInAndWarehouseInAndCreationDateBetween(Set<Product> products,
                                                                                                              List<InventoryTransactionType> transactionTypes,
                                                                                                              List<Warehouse> warehouses, LocalDateTime startDate,
                                                                                                              LocalDateTime endDate);

    public List<InventoryTransaction> findByTransactionTypeInAndWarehouseInAndCreationDateBetween(List<InventoryTransactionType> transactionTypes,
                                                                                                  List<Warehouse> warehouseId, LocalDateTime startDate,
                                                                                                  LocalDateTime endDate);


    @Query("select COALESCE(sum(it.quantity),0) from InventoryTransaction it where it.product in (?1) and it.warehouse in (?2) and it.transactionType in (?3) and it.creationDate between ?4 and ?5")
    public double getTotalQuantityByProductInWarehouseInAndTransactionTypeInAndDate(Set<Product> products,
                                                                                  List<Warehouse> warehouses,
                                                                                   List<InventoryTransactionType> transactionTypes,
                                                                                   LocalDateTime startDate,
                                                                                   LocalDateTime endDate);

    @Query("select COALESCE(sum(it.quantity),0) from InventoryTransaction it where it.warehouse in (?1) and it.transactionType in (?2) and it.creationDate between ?3 and ?4")
    public double getTotalQuantityByWarehouseInAndTransactionTypeInAndDate(List<Warehouse> warehouses,
                                                                                   List<InventoryTransactionType> transactionTypes,
                                                                                   LocalDateTime startDate,
                                                                                   LocalDateTime endDate);

}
