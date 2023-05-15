package com.xor.holdall.data.service.salesrefund;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefund;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesrefund.SalesRefundRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class SalesRefundService extends AbstractEntityFilterableCrudService<SalesOrderRefund, String> {

    private final SalesRefundRepository repo;

    private final InventoryTransactionRepository transactionRepository;

    protected SalesRefundService(SalesRefundRepository repo, InventoryTransactionRepository transactionRepository) {
        super(repo);
        this.repo = repo;
        this.transactionRepository = transactionRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(SalesOrderRefund salesOrderRefund) {
        if (StringUtils.isEmpty(salesOrderRefund.getSalesRefundNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesOrderRefund.setSalesRefundNo("HARF-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));
        }
    }

    private void afterSaveNew(SalesOrderRefund salesOrderRefund) {
        salesOrderRefund.getItems().forEach(salesRefundItem -> {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(salesRefundItem.getProduct());
            transaction.setQuantity(salesRefundItem.getQuantity());
            transaction.setWarehouse(salesRefundItem.getSoItem().getOrder().getWarehouse());
            transaction.setTransactionType(InventoryTransactionType.INVENTORY_COMMITTED_REFUND);
            transaction.setReferenceId(salesOrderRefund.getId());
            transaction.setCreationDate(LocalDate.now());

            transactionRepository.save(transaction);
        });
    }

    private void afterSave(SalesOrderRefund salesOrderRefund) {
        if (Objects.equals(salesOrderRefund.getApprovalStatus(), ApprovalStatus.DELETED)) {
            salesOrderRefund.getItems().forEach(salesRefundItem -> {
                var transaction = transactionRepository.findByReferenceId(salesRefundItem.getId());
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