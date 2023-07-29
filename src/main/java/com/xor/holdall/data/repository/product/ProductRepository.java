package com.xor.holdall.data.repository.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductRepository extends GWPagingSortingAndSearchRepo<Product, Long> {
    public Product findBySku(String sku);

    @Query("select prod from Product prod where prod.approvalStatus in (?1) order by (" +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?5 and ?6) -" +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4) and t.creationDate between ?5 and ?6))" +
            " * prod.price.price) DESC")
    public List<Product> findTopSelling(List<ApprovalStatus> status, List<Warehouse> warehouses, List<InventoryTransactionType> soldTransactionTypes,
                                        List<InventoryTransactionType> returnOrDamagedOrMissingTransactionTypes, LocalDateTime startDate, LocalDateTime endDate, Pageable page);

    @Query("select prod from Product prod where prod.approvalStatus in (?1) order by prod.lastInventoryUpdate DESC")
    public List<Product> findNewArrivals(List<ApprovalStatus> status, Pageable page);

    @Query("select prod from Product prod where prod.approvalStatus in (?1) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3)) -" +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4)) -" +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?5))) < ?6")
    public Page<Product> findAllLowOnStock(List<ApprovalStatus> status, List<Warehouse> warehouses,
                                           List<InventoryTransactionType> inwardTypes,
                                           List<InventoryTransactionType> outwardTypes,
                                           List<InventoryTransactionType> committedTypes,
                                           Double lowStockThreshold,
                                           Pageable page);

    @Query("select count(prod) from Product prod where prod.approvalStatus in (?1) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3)) -" +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4)) -" +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?5))) < ?6")
    public int countLowOnStock(List<ApprovalStatus> status, List<Warehouse> warehouses,
                               List<InventoryTransactionType> inwardTypes,
                               List<InventoryTransactionType> outwardTypes,
                               List<InventoryTransactionType> committedTypes,
                               Double lowStockThreshold);

    @Query("select prod from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?5 and ?6) - " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4) and t.creationDate between ?5 and ?6)) > 0")
    public List<Product> findAllDamagedProducts(String sku, List<Warehouse> warehouses,
                                                         List<InventoryTransactionType> damagedTypes,
                                                         List<InventoryTransactionType> damagedOutwardTypes,
                                                         LocalDateTime startDate,
                                                         LocalDateTime endDate);

    @Query("select count(prod) from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?5 and ?6) - " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4) and t.creationDate between ?5 and ?6)) > 0")
    public long countAllDamagedProducts(String sku, List<Warehouse> warehouses,
                                                List<InventoryTransactionType> damagedTypes,
                                                List<InventoryTransactionType> damagedOutwardTypes,
                                                LocalDateTime startDate,
                                                LocalDateTime endDate);


    @Query("select prod from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?4 and ?5) > 0")
    public List<Product> findAllMissingProducts(String sku, List<Warehouse> warehouses,
                                        List<InventoryTransactionType> missingTypes,
                                        LocalDateTime startDate,
                                        LocalDateTime endDate);

    @Query("select count(prod) from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?4 and ?5) > 0")
    public long countAllMissingProducts(String sku, List<Warehouse> warehouses,
                                                 List<InventoryTransactionType> missingTypes,
                                                 LocalDateTime startDate,
                                                 LocalDateTime endDate);


    @Query("select prod from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?6 and ?7) - " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4) and t.creationDate between ?6 and ?7)) > 0 or " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?5) and t.creationDate between ?6 and ?7)) > 0")
    public List<Product> findAllDamagedOrMissingProducts(String sku, List<Warehouse> warehouses,
                                                         List<InventoryTransactionType> damagedTypes,
                                                         List<InventoryTransactionType> damagedOutwardTypes,
                                                         List<InventoryTransactionType> missingTypes,
                                                         LocalDateTime startDate,
                                                         LocalDateTime endDate);


    @Query("select count(prod) from Product prod where (prod.name like %?1% or prod.sku like %?1%) and " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?3) and t.creationDate between ?6 and ?7) - " +
            "(select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?4) and t.creationDate between ?6 and ?7)) > 0 or " +
            "((select COALESCE(sum(t.quantity), 0) from InventoryTransaction t where t.warehouse in (?2) and t.product.id = prod.id and t.transactionType in (?5) and t.creationDate between ?6 and ?7)) > 0")
    public long countAllDamagedOrMissingProducts(String sku, List<Warehouse> warehouses,
                                                         List<InventoryTransactionType> damagedTypes,
                                                         List<InventoryTransactionType> nonDamagedTypes,
                                                         List<InventoryTransactionType> missingTypes,
                                                         LocalDateTime startDate,
                                                         LocalDateTime endDate);
}