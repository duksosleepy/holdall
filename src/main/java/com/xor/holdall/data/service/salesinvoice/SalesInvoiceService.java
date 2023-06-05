package com.xor.holdall.data.service.salesinvoice;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.CurrentFinancialYearData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class SalesInvoiceService extends AbstractEntityFilterableCrudService<SalesInvoice, String> {

    private final SalesInvoiceRepository _repo;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;
    private final CustomerPaymentRefundRepository refundRepository;

    protected SalesInvoiceService(SalesInvoiceRepository repo,
                                  InventoryTransactionRepository inventoryTransactionRepository,
                                  WarehouseTransactionService transactionService,
                                  LoyaltyPointsTransactionService loyaltyPointsTransactionService,
                                  CustomerPaymentRefundRepository refundRepository) {
        super(repo);
        this._repo = repo;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.refundRepository = refundRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    public SalesInvoice deleteInvoice(long invoiceId) {
        var loadedInvoice = this.getRepository().findById(invoiceId).orElse(null);
        if (Objects.isNull(loadedInvoice)) {
            return null;
        }

        loadedInvoice.getItems().forEach(item -> {
            InventoryTransaction transaction = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(), InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), loadedInvoice.getWarehouse().getId());
            if (Objects.nonNull(transaction)) {
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_CANCELLED);
                inventoryTransactionRepository.save(transaction);
            }
        });

        loadedInvoice.setApprovalStatus(ApprovalStatus.DELETED);
        return _repo.save(loadedInvoice);
    }

    public SalesInvoice refundInvoice(long invoiceId, List<SalesInvoiceItem> refundItems,
                                      double amountToRefund, String refundMode, double cashPaidToCustomer,
                                      double cashReturned, SalesReturnReason returnReason) {
        var loadedInvoice = this.getRepository().findById(invoiceId).orElse(null);
        if (Objects.isNull(loadedInvoice)) {
            return null;
        }

        for (SalesInvoiceItem refundItem : refundItems) {
            for (SalesInvoiceItem item : loadedInvoice.getItems()) {
                if (Objects.equals(refundItem.getId(), item.getId())) {
                    var refundedQuantity = item.getRefundedQuantity() + refundItem.getRefundedQuantity();
                    item.setRefundedQuantity(refundedQuantity);

                    InventoryTransaction found = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(),
                            InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), loadedInvoice.getWarehouse().getId());
                    if (Objects.nonNull(found)) {
                        InventoryTransaction transaction = new InventoryTransaction();
                        transaction.setProduct(item.getProduct());
                        transaction.setQuantity(item.getQuantity());
                        transaction.setWarehouse(loadedInvoice.getWarehouse());
                        if (returnReason.isDamagedInventoryReason()) {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN_DAMAGED);
                        } else {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_REFUND);
                        }

                        transaction.setReferenceId(item.getId());
                        transaction.setCreationDate(LocalDate.now());

                        inventoryTransactionRepository.save(transaction);
                    }
                }
            }
        }

        var refundAmount = amountToRefund;
        while (refundAmount > 0) {
            for (CustomerPaymentApply orderPayment : loadedInvoice.getOrderPayments()) {
                var payment = orderPayment.getPayment();
                double refunded = 0d;
                if (CollectionUtils.isNotEmpty(payment.getRefunds())) {
                    for (CustomerPaymentRefund refund : payment.getRefunds()) {
                        refunded += refund.getRefundAmount();
                    }
                }

                var canRefund = payment.getAmount() - refunded;
                if (canRefund > 0) {
                    CustomerPaymentRefund refund = new CustomerPaymentRefund();
                    refund.setOnInvoice(loadedInvoice);
                    refund.setPayment(orderPayment.getPayment());
                    refund.setDescription(returnReason.getReason());
                    refund.setReferenceNo(loadedInvoice.getInvoiceNo());
                    refund.setRefundMode(refundMode);
                    refund.setCashPaidToCustomer(cashPaidToCustomer);
                    refund.setCashReturned(cashReturned);

                    if (refundAmount > canRefund) {
                        refund.setRefundAmount(canRefund);
                        refundAmount -= canRefund;
                    } else {
                        refund.setRefundAmount(refundAmount);
                        refundAmount = 0;
                    }

                    refund = refundRepository.save(refund);
                    transactionService.saveTransactionFor(refund);
                    loyaltyPointsTransactionService.saveTransactionFor(refund);

                    if (amountToRefund <= 0) {
                        break;
                    }

                }
            }
        }


        return _repo.save(loadedInvoice);
    }

    private void beforeSaveNew(SalesInvoice invoice) {
        if (StringUtils.isBlank(invoice.getInvoiceNo())) {
            CurrentFinancialYearData currentFinancialYearData = CommonUtils.getCurrentFinancialYearData();
            String invoiceNo = "INV-" + currentFinancialYearData.getYearInStringFormat() + "-" + (_repo.countAllByWarehouseId(invoice.getWarehouse().getId()) + 1);
            invoice.setInvoiceNo(invoiceNo);
        }

        Double subTotal = Math.round(calculateSubTotal(invoice) * 100) / 100d;
        Double tax = Math.round(calculateTax(invoice) * 100) / 100d;
        Double discount = Math.round(calculateDiscount(invoice) * 100) / 100d;

        invoice.setOrderSubTotal(subTotal);
        invoice.setTotalTax(tax);
        invoice.setTotalDiscount(discount);
        Double totalAmt = (subTotal - discount) + invoice.getTotalShipping() + tax;
        invoice.setTotalAmount(totalAmt);

        if (Objects.isNull(invoice.getBillingAddress())) {
            invoice.setBillingAddress(invoice.getShippingAddress());
        }
    }

    private void afterSaveNew(SalesInvoice invoice) {
        var loadedInvoice = this.getRepository().findById(invoice.getId()).orElse(null);
        if (Objects.nonNull(loadedInvoice)) {
            loadedInvoice.getItems().forEach(item -> {
                if (Objects.isNull(item.getSoItem())) {
                    InventoryTransaction transaction = new InventoryTransaction();
                    transaction.setProduct(item.getProduct());
                    transaction.setQuantity(item.getQuantity());
                    transaction.setWarehouse(loadedInvoice.getWarehouse());
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_OUTWARD_INVOICED);
                    transaction.setReferenceId(item.getId());
                    transaction.setCreationDate(LocalDate.now());

                    inventoryTransactionRepository.save(transaction);
                }
            });
        }
    }

    private Double calculateSubTotal(SalesInvoice invoice) {
        double subTotal = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            subTotal += this.calculateSubTotal(item);
        }

        return subTotal;
    }

    private Double calculateSubTotal(SalesInvoiceItem invoiceItem) {
        return invoiceItem.getPrice() * invoiceItem.getQuantity();
    }

    private Double calculateTax(SalesInvoice invoice) {
        double totalTax = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            totalTax += this.calculateTax(item);
        }

        totalTax += Math.round((invoice.getTotalShipping() * AppConstants.SHIPPING_TAX) * 100) / 100d;
        return totalTax;
    }

    private Double calculateTax(SalesInvoiceItem invoiceItem) {
        return ((invoiceItem.getPrice() - calculateDiscountSingle(invoiceItem)) * (invoiceItem.getTax() / 100))
                * invoiceItem.getQuantity();
    }

    private Double calculateDiscount(SalesInvoice invoice) {
        double subTotal = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            subTotal += this.calculateDiscount(item);
        }

        return subTotal;
    }

    private Double calculateDiscount(SalesInvoiceItem invoiceItem) {
        return (invoiceItem.getPrice() * (invoiceItem.getDiscount() / 100)) * invoiceItem.getQuantity();
    }

    private Double calculateDiscountSingle(SalesInvoiceItem invoiceItem) {
        return (invoiceItem.getPrice() * (invoiceItem.getDiscount() / 100));
    }

}
