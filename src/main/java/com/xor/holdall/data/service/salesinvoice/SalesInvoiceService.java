package com.xor.holdall.data.service.salesinvoice;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.CurrentFinancialYearData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;
import com.xor.holdall.data.model.salesinvoice.exchange.SalesInvoiceExchangeItem;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentApplyRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.service.salesorder.creditnote.CreditNoteService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class SalesInvoiceService extends AbstractEntityFilterableCrudService<SalesInvoice, String> {

    private final SalesInvoiceRepository _repo;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;
    private final CustomerPaymentService customerPaymentService;
    private final CustomerPaymentRefundRepository refundRepository;
    private final CustomerPaymentApplyRepository paymentApplyRepository;

    protected SalesInvoiceService(SalesInvoiceRepository repo,
                                  InventoryTransactionRepository inventoryTransactionRepository,
                                  WarehouseTransactionService transactionService,
                                  LoyaltyPointsTransactionService loyaltyPointsTransactionService,
                                  CustomerPaymentService customerPaymentService,
                                  CustomerPaymentRefundRepository refundRepository,
                                  CustomerPaymentApplyRepository paymentApplyRepository) {
        super(repo);
        this._repo = repo;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.customerPaymentService = customerPaymentService;
        this.refundRepository = refundRepository;
        this.paymentApplyRepository = paymentApplyRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addBeforeSaveCallback(this::beforeSave);
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    public SalesInvoice deleteInvoice(long invoiceId) {
        var loadedInvoice = this.getRepository().findById(invoiceId).orElse(null);
        if (Objects.isNull(loadedInvoice)) {
            return null;
        }

        loadedInvoice.getItems().forEach(item -> {
            InventoryTransaction transaction = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(), InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), loadedInvoice.getWarehouse().getId());
            if (Objects.nonNull(transaction)) {
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_INVOICE_CANCELLED);
                inventoryTransactionRepository.save(transaction);
            }
        });

        loadedInvoice.setApprovalStatus(ApprovalStatus.DELETED);
        return _repo.save(loadedInvoice);
    }

    public SalesInvoice refundInvoice(long invoiceId, List<SalesInvoiceItem> refundItems,
                                      double amountToRefund, PaymentMethod paymentMethod, double cashPaidToCustomer,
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
                        transaction.setQuantity(refundItem.getRefundedQuantity());
                        transaction.setWarehouse(loadedInvoice.getWarehouse());
                        if (returnReason.isDamagedInventoryReason()) {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_INVOICE_RETURN_DAMAGED);
                        } else {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INVOICE_RETURN_REFUND);
                        }

                        transaction.setReferenceId(item.getId());
                        transaction.setCreationDate(LocalDateTime.now());
                        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUser());

                        inventoryTransactionRepository.save(transaction);
                    }
                }
            }
        }

        createRefund(loadedInvoice, returnReason, paymentMethod, cashPaidToCustomer, cashReturned, amountToRefund);
        setInvoiceTotals(loadedInvoice);
        return _repo.save(loadedInvoice);
    }

    public SalesInvoice exchangeInvoice(long originalInvoiceId, List<SalesInvoiceExchangeItem> exchangeItems,
                                        double amountPaid, double extraAmountToRefund, PaymentMethod paymentMethod,
                                        double cashPaid, double cashReturned, SalesReturnReason refundReason) {

        var originalInvoice = this.getRepository().findById(originalInvoiceId).orElse(null);
        if (Objects.isNull(originalInvoice)) {
            return null;
        }

        Set<SalesInvoiceItem> newItems = new HashSet<>();
        for (SalesInvoiceExchangeItem exchangeItem : exchangeItems) {
            SalesInvoiceItem invoiceItem = new SalesInvoiceItem();
            invoiceItem.setProduct(exchangeItem.getExchangeProduct());
            invoiceItem.setQuantity(exchangeItem.getQuantityExchanged());

            double price = exchangeItem.getExchangeProduct().getPrice().getPrice() * exchangeItem.getQuantityExchanged();
            double tax = price * (exchangeItem.getExchangeProduct().getPrice().getTaxClass().getTax() / 100);
            invoiceItem.setPrice(price);
            invoiceItem.setTax(tax);
            invoiceItem.setDiscount(exchangeItem.getDiscount());
            newItems.add(invoiceItem);

            for (SalesInvoiceItem item : originalInvoice.getItems()) {
                if (Objects.equals(exchangeItem.getSalesInvoiceItem().getId(), item.getId())) {
                    var exchangedQuantity = item.getExchangedQuantity() + exchangeItem.getQuantityExchanged();
                    item.setExchangedQuantity(exchangedQuantity);
                    InventoryTransaction found = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(),
                            InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), originalInvoice.getWarehouse().getId());
                    if (Objects.nonNull(found)) {
                        InventoryTransaction transaction = new InventoryTransaction();
                        transaction.setProduct(item.getProduct());
                        transaction.setQuantity(exchangeItem.getQuantityExchanged());
                        transaction.setWarehouse(originalInvoice.getWarehouse());
                        if (refundReason.isDamagedInventoryReason()) {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_INVOICE_RETURN_DAMAGED);
                        } else {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_EXCHANGE);
                        }
                        transaction.setReferenceId(item.getId());
                        transaction.setCreationDate(LocalDateTime.now());
                        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUser());
                        inventoryTransactionRepository.save(transaction);
                    }
                }
            }
        }

        if (amountPaid > 0) {
            CustomerPayment payment = new CustomerPayment();
            payment.setCustomer(originalInvoice.getCustomer());
            payment.setAmount(amountPaid);
            payment.setCashReturned(cashReturned);
            payment.setPaymentMethod(paymentMethod);
            payment.setCashPaidByCustomer(cashPaid);
            payment = customerPaymentService.save(payment);

            var paymentApply = new CustomerPaymentApply();
            paymentApply.setOnInvoice(originalInvoice);
            paymentApply.setOrderNo(originalInvoice.getInvoiceNo());
            paymentApply.setAmountApplied(amountPaid);
            paymentApply.setPayment(payment);
            paymentApply = paymentApplyRepository.save(paymentApply);
            transactionService.saveTransactionFor(paymentApply, WarehouseTransactionChannel.OFFLINE_INVOICE);
            loyaltyPointsTransactionService.saveTransactionFor(paymentApply);
        } else if (extraAmountToRefund > 0) {
            createRefund(originalInvoice, refundReason, paymentMethod, cashPaid, cashReturned, extraAmountToRefund);
        }

        originalInvoice.getItems().addAll(newItems);
        return this.save(originalInvoice);
    }

    private void createRefund(SalesInvoice invoice, SalesReturnReason refundReason, PaymentMethod paymentMethod,
                              double cashPaid, double cashReturned,
                              double amountToRefund) {
        var refundAmount = amountToRefund;
        while (refundAmount > 0) {
            for (CustomerPaymentApply orderPayment : invoice.getOrderPayments()) {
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
                    refund.setOnInvoice(invoice);
                    refund.setPayment(orderPayment.getPayment());
                    refund.setDescription(refundReason.getReason());
                    refund.setReferenceNo(invoice.getInvoiceNo());
                    refund.setRefundMode(paymentMethod);
                    refund.setCashPaidToCustomer(cashPaid);
                    refund.setCashReturned(cashReturned);

                    if (refundAmount > canRefund) {
                        refund.setRefundAmount(canRefund);
                        refundAmount -= canRefund;
                    } else {
                        refund.setRefundAmount(refundAmount);
                        refundAmount = 0;
                    }

                    refund = refundRepository.save(refund);
                    transactionService.saveTransactionFor(refund, WarehouseTransactionChannel.OFFLINE_INVOICE);
                    loyaltyPointsTransactionService.saveTransactionFor(refund);
                    if (amountToRefund <= 0) {
                        break;
                    }

                }
            }
        }
    }

    private void beforeSaveNew(SalesInvoice invoice) {
        if (StringUtils.isBlank(invoice.getInvoiceNo())) {
            CurrentFinancialYearData currentFinancialYearData = CommonUtils.getCurrentFinancialYearData();
            String invoiceNo = "INV-" + currentFinancialYearData.getYearInStringFormat() + "-" + (_repo.countAllByWarehouseId(invoice.getWarehouse().getId()) + 1);
            invoice.setInvoiceNo(invoiceNo);
        }

        setInvoiceTotals(invoice);

        if (Objects.isNull(invoice.getBillingAddress())) {
            invoice.setBillingAddress(invoice.getShippingAddress());
        }
    }

    private void beforeSave(SalesInvoice invoice) {
        if (invoice.isNew()) {
            return;
        }

        setInvoiceTotals(invoice);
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
                    transaction.setCreationDate(LocalDateTime.now());
                    transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUser());

                    inventoryTransactionRepository.save(transaction);
                }
            });
        }
    }

    private void afterSave(SalesInvoice invoice) {
        var loadedInvoice = this.getRepository().findById(invoice.getId()).orElse(null);
        if (Objects.nonNull(loadedInvoice)) {
            loadedInvoice.getItems().forEach(item -> {
                InventoryTransaction found = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(),
                        InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), invoice.getWarehouse().getId());

                if (Objects.nonNull(found) && Objects.equals(found.getQuantity(), item.getQuantity())) {
                    return;
                }

                if (Objects.isNull(item.getSoItem()) && Objects.nonNull(found)) {
                    found.setQuantity(item.getQuantity());
                    inventoryTransactionRepository.save(found);
                } else if (Objects.isNull(item.getSoItem())) {
                    InventoryTransaction transaction = new InventoryTransaction();
                    transaction.setProduct(item.getProduct());
                    transaction.setQuantity(item.getQuantity());
                    transaction.setWarehouse(loadedInvoice.getWarehouse());
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_OUTWARD_INVOICED);
                    transaction.setReferenceId(item.getId());
                    transaction.setCreationDate(LocalDateTime.now());
                    transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUser());

                    inventoryTransactionRepository.save(transaction);
                }
            });
        }
    }

    private void setInvoiceTotals(SalesInvoice invoice) {
        Double subTotal = Math.round(calculateSubTotal(invoice) * 100) / 100d;
        Double tax = Math.round(calculateTax(invoice) * 100) / 100d;
        Double discount = Math.round(calculateDiscount(invoice) * 100) / 100d;
        Double loyaltyDiscount = Math.round(calculateLoyaltyDiscount(invoice) * 100) / 100d;
        Double totalAmt = (subTotal - discount - loyaltyDiscount) + invoice.getTotalShipping() + tax;

        invoice.setOrderSubTotal(subTotal);
        invoice.setTotalTax(tax);
        invoice.setTotalDiscount(discount);
        invoice.setTotalAmount(totalAmt);
        invoice.setLoyaltyPointsApplied(loyaltyDiscount);
    }

    private Double calculateSubTotal(SalesInvoice invoice) {
        double subTotal = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            subTotal += this.calculateSubTotal(item);
        }

        return subTotal;
    }

    private Double calculateSubTotal(SalesInvoiceItem invoiceItem) {
        return invoiceItem.getPrice() * (invoiceItem.getQuantity() - invoiceItem.getExchangedQuantity() - invoiceItem.getRefundedQuantity());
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
        var totalItemDiscount = calculateDiscount(invoiceItem) - invoiceItem.getLoyaltyPointsDiscount();
        return ((invoiceItem.getPrice() - totalItemDiscount) * (invoiceItem.getTax() / 100))
                * (invoiceItem.getQuantity() - invoiceItem.getExchangedQuantity());
    }

    private Double calculateDiscount(SalesInvoice invoice) {
        double subTotal = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            subTotal += this.calculateDiscount(item);
        }

        return subTotal;
    }

    private Double calculateLoyaltyDiscount(SalesInvoice invoice) {
        double subTotal = 0d;
        for (SalesInvoiceItem item : invoice.getItems()) {
            subTotal += this.calculateLoyaltyDiscount(item);
        }

        return subTotal;
    }

    private Double calculateDiscount(SalesInvoiceItem invoiceItem) {
        return (invoiceItem.getPrice() * (invoiceItem.getDiscount() / 100)) *
                (invoiceItem.getQuantity() - invoiceItem.getExchangedQuantity() - invoiceItem.getRefundedQuantity());
    }

    private Double calculateLoyaltyDiscount(SalesInvoiceItem invoiceItem) {
        var quantityFinal = invoiceItem.getQuantity() - invoiceItem.getExchangedQuantity() - invoiceItem.getRefundedQuantity();
        return (quantityFinal > 0) ? invoiceItem.getLoyaltyPointsDiscount() : 0;
    }
}
