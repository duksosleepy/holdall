package com.xor.holdall.data.service.salesrefund;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.config.async.ASyncUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefund;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesrefund.SalesRefundRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class SalesOrderRefundService extends AbstractEntityFilterableCrudService<SalesOrderRefund, String> {

    private final SalesRefundRepository repo;

    private final InventoryTransactionRepository transactionRepository;

    private final SalesOrderRepository orderRepository;

    private final SalesOrderItemRepository soItemRepository;

    private final ASyncUtils aSyncUtils;

    protected SalesOrderRefundService(SalesRefundRepository repo, InventoryTransactionRepository transactionRepository,
                                      SalesOrderRepository orderRepository, SalesOrderItemRepository soItemRepository,
                                      ASyncUtils aSyncUtils) {
        super(repo);
        this.repo = repo;
        this.transactionRepository = transactionRepository;
        this.orderRepository = orderRepository;
        this.soItemRepository = soItemRepository;
        this.aSyncUtils = aSyncUtils;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(SalesOrderRefund salesOrderRefund) {
        if (StringUtils.isEmpty(salesOrderRefund.getSalesRefundNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesOrderRefund.setSalesRefundNo("SORFND-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));
        }
    }

    private void afterSaveNew(SalesOrderRefund salesOrderRefund) {
        salesOrderRefund.getForOrder().addLogEntry("Refund " + salesOrderRefund.getSalesRefundNo() + " created for order.");
        var savedOrder = orderRepository.save(salesOrderRefund.getForOrder());

        salesOrderRefund.getItems().forEach(salesReturnItem -> {
            var soItem = salesReturnItem.getSoItem();
            soItem.setQuantityRefunded(soItem.getQuantityRefunded() + salesReturnItem.getQuantity());
            soItemRepository.save(soItem);
        });

        aSyncUtils.executeOperation(() -> {
            salesOrderRefund.getItems().forEach(salesRefundItem -> {
                InventoryTransaction transaction = new InventoryTransaction();
                transaction.setProduct(salesRefundItem.getProduct());
                transaction.setQuantity(salesRefundItem.getQuantity());
                transaction.setWarehouse(savedOrder.getWarehouse());

                InventoryTransactionType transactionType = null;
                if (salesRefundItem.getRefundReason().isDamagedInventoryReason()) {
                    transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND_DAMAGED;
                } else if (salesRefundItem.getRefundReason().isMissingInventoryReason()) {
                    transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND_MISSING;
                } else {
                    transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND;
                }

                transaction.setTransactionType(transactionType);
                transaction.setReferenceId(salesOrderRefund.getId());
                transaction.setCreationDate(LocalDateTime.now());

                transactionRepository.save(transaction);
            });
        });
    }

    private void afterSave(SalesOrderRefund salesOrderRefund) {
        if (Objects.equals(salesOrderRefund.getApprovalStatus(), ApprovalStatus.DELETED)) {
            salesOrderRefund.getItems().forEach(salesRefundItem -> {
                var transaction = transactionRepository.findByReferenceIdAndWarehouseId(salesRefundItem.getId(), salesOrderRefund.getForOrder().getWarehouse().getId());
                if (Objects.nonNull(transaction)) {
                    transactionRepository.delete(transaction);
                }
            });
        }
    }


    public List<SalesOrderRefund> findAllByForOrderId(long orderId) {
        return repo.findAllByForOrderId(orderId);
    }
}