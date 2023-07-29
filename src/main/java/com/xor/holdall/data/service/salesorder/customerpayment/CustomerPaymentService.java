package com.xor.holdall.data.service.salesorder.customerpayment;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentApplyRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRepository;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class CustomerPaymentService extends AbstractEntityFilterableCrudService<CustomerPayment, Long> {

    private final CustomerPaymentRepository _repo;
    private final CustomerPaymentApplyRepository customerPaymentApplyRepository;
    private final CustomerPaymentRefundRepository customerPaymentRefundRepository;

    private final WarehouseTransactionService transactionService;

    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    protected CustomerPaymentService(CustomerPaymentRepository repo,
                                     CustomerPaymentApplyRepository customerPaymentApplyRepository,
                                     CustomerPaymentRefundRepository customerPaymentRefundRepository,
                                     WarehouseTransactionService transactionService,
                                     LoyaltyPointsTransactionService loyaltyPointsTransactionService) {
        super(repo);
        this._repo = repo;
        this.customerPaymentApplyRepository = customerPaymentApplyRepository;
        this.customerPaymentRefundRepository = customerPaymentRefundRepository;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        addBeforeSaveNewCallback(this::beforeSaveNew);
    }

    private void beforeSaveNew(CustomerPayment customerPayment) {
        if (StringUtils.isEmpty(customerPayment.getCustomerPaymentNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            customerPayment.setCustomerPaymentNo(("HACP-" + finYearData.getYearInStringFormat() + "-" + (_repo.count() + 1)));
        }

        if (Objects.nonNull(customerPayment.getPaymentReceivedAt())) {
            customerPayment.setPaymentReceivedAt(LocalDateTime.now());
        }
    }

    public CustomerPayment applyPayment(CustomerPayment payment, SalesOrder order, Double amount) {
        CustomerPaymentApply applyDetails = new CustomerPaymentApply();
        applyDetails.setAmountApplied(amount);
        applyDetails.setOnOrder(order);
        applyDetails.setPayment(payment);
        applyDetails.setOrderNo(order.getOrderNo());

        var appliedPayment = customerPaymentApplyRepository.save(applyDetails);
        transactionService.saveTransactionFor(appliedPayment, WarehouseTransactionChannel.ONLINE_ORDER);
        loyaltyPointsTransactionService.saveTransactionFor(appliedPayment);
        return _repo.findById(payment.getId()).orElse(null);
    }

    public CustomerPayment refundPayment(CustomerPayment payment, SalesOrder order, Double refundAmount,
                                         String reason, PaymentMethod refundMode) {
        CustomerPaymentRefund refundDetails = new CustomerPaymentRefund();
        refundDetails.setRefundAmount(refundAmount);
        refundDetails.setOnOrder(order);
        refundDetails.setPayment(payment);
        refundDetails.setReferenceNo(order.getOrderNo());
        refundDetails.setDescription(reason);
        refundDetails.setRefundMode(refundMode);
        refundDetails = customerPaymentRefundRepository.save(refundDetails);
        transactionService.saveTransactionFor(refundDetails, WarehouseTransactionChannel.ONLINE_ORDER);
        loyaltyPointsTransactionService.saveTransactionFor(refundDetails);

        return _repo.findById(payment.getId()).orElse(null);
    }

    public CustomerPaymentApplyRepository getCustomerPaymentApplyRepository() {
        return this.customerPaymentApplyRepository;
    }

    public CustomerPaymentRefundRepository getCustomerPaymentRefundRepository() {
        return this.customerPaymentRefundRepository;
    }
}
