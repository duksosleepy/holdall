package com.xor.holdall.data.service.salesrefund;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesrefund.SalesRefund;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesrefund.SalesRefundRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class SalesRefundService extends AbstractEntityFilterableCrudService<SalesRefund, String> {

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

    private void beforeSaveNew(SalesRefund salesRefund) {
        if (StringUtils.isEmpty(salesRefund.getSalesRefundNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesRefund.setSalesRefundNo("HARF-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));
        }
    }

    private void afterSaveNew(SalesRefund salesRefund) {
        salesRefund.getItems().forEach(salesRefundItem -> {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(salesRefundItem.getProduct());
            transaction.setQuantity(salesRefundItem.getQuantity());
            transaction.setWarehouse(salesRefundItem.getSoItem().getOrder().getWarehouse());
            transaction.setTransactionType(InventoryTransactionType.INVENTORY_COMMITTED_REFUND);
            transaction.setReferenceId(salesRefund.getId());
            transaction.setCreationDate(LocalDate.now());

            transactionRepository.save(transaction);
        });
    }

    private void afterSave(SalesRefund salesRefund) {
        if (Objects.equals(salesRefund.getApprovalStatus(), ApprovalStatus.DELETED)) {
            salesRefund.getItems().forEach(salesRefundItem -> {
                var transaction = transactionRepository.findByReferenceId(salesRefundItem.getId());
                if (Objects.nonNull(transaction)) {
                    transactionRepository.delete(transaction);
                }
            });
        }
    }


    public List<SalesRefund> findAllByForOrderId(long orderId) {
        return repo.findAllByForOrderId(orderId);
    }
}
