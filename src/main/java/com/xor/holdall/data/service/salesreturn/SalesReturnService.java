package com.xor.holdall.data.service.salesreturn;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesreturn.SalesReturn;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesreturn.SalesReturnRepository;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class SalesReturnService extends AbstractEntityFilterableCrudService<SalesReturn, String> {

    private final SalesReturnRepository repo;

    private final InventoryTransactionRepository transactionRepository;


    protected SalesReturnService(SalesReturnRepository repo, InventoryTransactionRepository transactionRepository) {
        super(repo);
        this.repo = repo;
        this.transactionRepository = transactionRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(SalesReturn salesReturn) {
        if (StringUtils.isEmpty(salesReturn.getSalesReturnNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesReturn.setSalesReturnNo("HART-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));
        }
    }

    private void afterSaveNew(SalesReturn salesReturn) {
        salesReturn.getItems().forEach(salesReturnItem -> {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(salesReturnItem.getProduct());
            transaction.setQuantity(salesReturnItem.getQuantity());
            transaction.setWarehouse(salesReturnItem.getSoItem().getOrder().getWarehouse());
            if (StringUtils.equals(AppConstants.RETURN_REASON_DAMAGED, salesReturnItem.getReturnReason())) {
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN_DAMAGED);
            } else {
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN);
            }
            transaction.setReferenceId(salesReturn.getId());
            transaction.setCreationDate(LocalDate.now());

            transactionRepository.save(transaction);
        });
    }

    private void afterSave(SalesReturn salesReturn) {
        if (Objects.equals(salesReturn.getApprovalStatus(), ApprovalStatus.DELETED)) {
            salesReturn.getItems().forEach(salesReturnItem -> {
                var transaction = transactionRepository.findByReferenceId(salesReturnItem.getId());
                if (Objects.nonNull(transaction)) {
                    transactionRepository.delete(transaction);
                }
            });
        }
    }


    public List<SalesReturn> findAllByForOrderId(long orderId) {
        return repo.findAllByForOrderId(orderId);
    }
}
