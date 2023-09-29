package com.xor.holdall.data.repository.warehouse;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface WarehouseTransactionRepository extends GWPagingSortingAndSearchRepo<WarehouseTransaction, Long> {
    public WarehouseTransaction findByReferenceIdAndTransactionTypeAndTransactionModeAndWarehouseId(long referenceId, WarehouseTransactionType transactionType, PaymentMethod transactionMode, long warehouseId);

    public List<WarehouseTransaction> findAllByWarehouseIdAndCreationDateBetween(long warehouseId, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByWarehouseIdAndCreationDateBetweenAndCreatedBy(long warehouseId, LocalDateTime startDate, LocalDateTime endDate, AppUser createdBy);

    public List<WarehouseTransaction> findAllByTransactionTypeAndWarehouseIdAndCreationDateBetween(WarehouseTransactionType transactionType, long warehouseId, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(WarehouseTransactionType transactionType, PaymentMethod transactionMode, long warehouseId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode = ?2 and trn.warehouse.id = ?3 and trn.creationDate between ?4 and ?5")
    public Double findSumByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(WarehouseTransactionType transactionType, PaymentMethod transactionMode, long warehouseId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode = ?2 and trn.warehouse.id = ?3 and trn.creationDate between ?4 and ?5 and trn.createdBy = ?6")
    public Double getTotalByFilters(WarehouseTransactionType transactionType, PaymentMethod transactionMode, long warehouseId, LocalDateTime startDate, LocalDateTime endDate, AppUser createdBy);

    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode in ?2 and trn.warehouse in (?3) and trn.creationDate between ?4 and ?5")
    public Double getTotalAmount(WarehouseTransactionType transactionType, List<PaymentMethod> transactionMode, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode in ?2 and trn.warehouse in (?3) and trn.creationDate between ?4 and ?5 and trn.transactionChannel not in (?6)")
    public Double getTotalAmountForWarehouses(WarehouseTransactionType transactionType, List<PaymentMethod> transactionMode,
                                              List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate,
                                              List<WarehouseTransactionChannel> ignoreChannels);

    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode in ?2 and trn.warehouse in (?3) and trn.transactionChannel in (?4) and trn.creationDate between ?5 and ?6 and trn.referenceId > 0")
    public Double getTotalAmountForWarehousesAndChannel(WarehouseTransactionType transactionType, List<PaymentMethod> transactionMode, List<Warehouse> warehouses, List<WarehouseTransactionChannel> transactionChannel, LocalDateTime startDate, LocalDateTime endDate);



    @Query("select sum(trn.amount) from WarehouseTransaction trn where trn.transactionMode = ?1 and trn.warehouse.id = ?2 and trn.creationDate between ?3 and ?4")
    public Double findSumByTransactionModeAndWarehouseIdAndCreationDateBetween(PaymentMethod transactionMode, long warehouseId, LocalDateTime startDate, LocalDateTime endDate);


    public List<WarehouseTransaction> findAllByWarehouseInAndCreationDateBetween(List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionTypeAndWarehouseInAndCreationDateBetween(WarehouseTransactionType transactionType, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionModeAndWarehouseInAndCreationDateBetween(PaymentMethod transactionMode, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionChannelAndWarehouseInAndCreationDateBetween(WarehouseTransactionChannel channel, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionTypeAndTransactionModeAndWarehouseInAndCreationDateBetween(WarehouseTransactionType transactionType, PaymentMethod transactionMode, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionTypeAndTransactionChannelAndWarehouseInAndCreationDateBetween(WarehouseTransactionType transactionType, WarehouseTransactionChannel transactionChannel, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionModeAndTransactionChannelAndWarehouseInAndCreationDateBetween(PaymentMethod transactionMode, WarehouseTransactionChannel transactionChannel, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);

    public List<WarehouseTransaction> findAllByTransactionTypeAndTransactionModeAndTransactionChannelAndWarehouseInAndCreationDateBetween(WarehouseTransactionType transactionType, PaymentMethod transactionMode, WarehouseTransactionChannel transactionChannel, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);


    //***************** Sum by filters ********************* //
    @Query("select coalesce(sum(trn.amount), 0) from WarehouseTransaction trn where trn.transactionType = ?1 and trn.transactionMode in (?2) and trn.transactionChannel in (?3) and trn.warehouse in (?4) and trn.creationDate between ?5 and ?6")
    public double sumForReport(WarehouseTransactionType transactionType, List<PaymentMethod> modes, List<WarehouseTransactionChannel> channels, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate);
}
