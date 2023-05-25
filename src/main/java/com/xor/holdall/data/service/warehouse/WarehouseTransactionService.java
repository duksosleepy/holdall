package com.xor.holdall.data.service.warehouse;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.warehouse.WarehouseTransactionRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class WarehouseTransactionService extends AbstractEntityFilterableCrudService<WarehouseTransaction, String> {
    protected WarehouseTransactionService(WarehouseTransactionRepository repo) {
        super(repo);
    }

    public void saveTransactionFor(CustomerPaymentApply paymentApply) {
        WarehouseTransaction transaction = new WarehouseTransaction();
        if (Objects.nonNull(paymentApply.getOnOrder())) {
            transaction.setWarehouse(paymentApply.getOnOrder().getWarehouse());
        } else if (Objects.nonNull(paymentApply.getOnInvoice())) {
            transaction.setWarehouse(paymentApply.getOnInvoice().getWarehouse());
        }

        transaction.setTransactionType(WarehouseTransactionType.CREDIT);
        transaction.setAmount(paymentApply.getAmountApplied());
        transaction.setTransactionMode(EComAppUtils.paymentMethodToWarehouseTransactionMode(paymentApply.getPayment().getPaymentMethod()));
        transaction.setReferenceId(paymentApply.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);

        save(transaction);

    }

    public void saveTransactionFor(CustomerPaymentRefund paymentRefund) {
        WarehouseTransaction transaction = new WarehouseTransaction();
        if (Objects.nonNull(paymentRefund.getOnOrder())) {
            transaction.setWarehouse(paymentRefund.getOnOrder().getWarehouse());
        } else if (Objects.nonNull(paymentRefund.getOnInvoice())) {
            transaction.setWarehouse(paymentRefund.getOnInvoice().getWarehouse());
        }

        transaction.setTransactionType(WarehouseTransactionType.DEBIT);
        transaction.setAmount(paymentRefund.getRefundAmount());
        transaction.setTransactionMode(EComAppUtils.paymentMethodToWarehouseTransactionMode(paymentRefund.getPayment().getPaymentMethod()));
        transaction.setReferenceId(paymentRefund.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);

        save(transaction);

    }
}
