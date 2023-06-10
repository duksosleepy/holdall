package com.xor.holdall.data.service.salesinvoice;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.CurrentFinancialYearData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;
import com.xor.holdall.data.model.salesinvoice.exchange.SalesInvoiceExchangeItem;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteItem;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.settings.PaymentMethod;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SalesInvoiceService extends AbstractEntityFilterableCrudService<SalesInvoice, String> {

    private final SalesInvoiceRepository _repo;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;
    private final CustomerPaymentService customerPaymentService;
    private final CustomerPaymentRefundRepository refundRepository;
    private final CustomerPaymentApplyRepository paymentApplyRepository;
    private final CreditNoteService creditNoteService;

    protected SalesInvoiceService(SalesInvoiceRepository repo,
                                  InventoryTransactionRepository inventoryTransactionRepository,
                                  WarehouseTransactionService transactionService,
                                  LoyaltyPointsTransactionService loyaltyPointsTransactionService,
                                  CustomerPaymentService customerPaymentService,
                                  CustomerPaymentRefundRepository refundRepository,
                                  CustomerPaymentApplyRepository paymentApplyRepository,
                                  CreditNoteService creditNoteService) {
        super(repo);
        this._repo = repo;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.customerPaymentService = customerPaymentService;
        this.refundRepository = refundRepository;
        this.paymentApplyRepository = paymentApplyRepository;
        this.creditNoteService = creditNoteService;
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
                transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_CANCELLED);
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
                        transaction.setQuantity(item.getQuantity());
                        transaction.setWarehouse(loadedInvoice.getWarehouse());
                        if (returnReason.isDamagedInventoryReason()) {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN_DAMAGED);
                        } else {
                            transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_REFUND);
                        }

                        transaction.setReferenceId(item.getId());
                        transaction.setCreationDate(LocalDateTime.now());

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
                    refund.setRefundMode(paymentMethod);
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

    public SalesInvoice exchangeInvoice(long originalInvoiceId, List<SalesInvoiceExchangeItem> exchangeItems,
                                        double amountPaid, double amountToRefund, PaymentMethod paymentMethod,
                                        double cashByCustomer,
                                        double cashReturned) {
        var originalInvoice = this.getRepository().findById(originalInvoiceId).orElse(null);
        if (Objects.isNull(originalInvoice)) {
            return null;
        }

        Set<SalesInvoiceItem> newItems = new HashSet<>();
        Set<CreditNoteItem> creditNoteItems = new HashSet<>();
        for (SalesInvoiceExchangeItem exchangeItem : exchangeItems) {
            CreditNoteItem creditNoteItem = new CreditNoteItem();
            creditNoteItem.setPrice(exchangeItem.getSalesInvoiceItem().getPrice());
            creditNoteItem.setCreditedItem(exchangeItem.getProduct());
            creditNoteItem.setQuantity(exchangeItem.getQuantityExchanged());
            creditNoteItem.setSoInvoiceItem(exchangeItem.getSalesInvoiceItem());
            creditNoteItem.setTax(exchangeItem.getSalesInvoiceItem().getTax());
            creditNoteItem.setApprovalStatus(ApprovalStatus.APPROVED);

            SalesInvoiceItem invoiceItem = new SalesInvoiceItem();
            invoiceItem.setPrice(exchangeItem.getExchangeProduct().getPrice().getPrice());
            invoiceItem.setDiscount(0d);
            invoiceItem.setProduct(exchangeItem.getExchangeProduct());
            invoiceItem.setQuantity(exchangeItem.getQuantityExchanged());
            invoiceItem.setTax(exchangeItem.getTax());
            newItems.add(invoiceItem);

            for (SalesInvoiceItem item : originalInvoice.getItems()) {
                if (Objects.equals(exchangeItem.getSalesInvoiceItem().getId(), item.getId())) {
                    var refundedQuantity = item.getRefundedQuantity() + exchangeItem.getQuantityExchanged();
                    item.setRefundedQuantity(refundedQuantity);

                    InventoryTransaction found = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(item.getProduct().getId(),
                            InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, item.getId(), originalInvoice.getWarehouse().getId());
                    if (Objects.nonNull(found)) {
                        InventoryTransaction transaction = new InventoryTransaction();
                        transaction.setProduct(item.getProduct());
                        transaction.setQuantity(item.getQuantity());
                        transaction.setWarehouse(originalInvoice.getWarehouse());
                        transaction.setTransactionType(InventoryTransactionType.INVENTORY_RETURN_EXCHANGE);
                        transaction.setReferenceId(item.getId());
                        transaction.setCreationDate(LocalDateTime.now());
                        inventoryTransactionRepository.save(transaction);
                    }
                }
            }
        }

        CreditNote creditNote = new CreditNote();
        creditNote.setItems(creditNoteItems);
        creditNote.setCutsomer(originalInvoice.getCustomer());
        creditNote = creditNoteService.save(creditNote);

        originalInvoice.getItems().addAll(newItems);
        setInvoiceTotals(originalInvoice);


        var creditsAvailable = creditNote.getTotalAmount();
        CreditNoteCreditApply creditApply = new CreditNoteCreditApply();
        creditApply.setAppliedOnInvoice(originalInvoice);
        creditApply.setCreditNote(creditNote);
        if (amountPaid > 0) {
            creditApply.setAmountApplied(creditsAvailable);
        } else if (amountToRefund > 0) {
            var creditsToApply = creditsAvailable - amountToRefund;
            creditApply.setAmountApplied(creditsToApply);
        } else {
            creditApply.setAmountApplied(creditsAvailable);
        }

        creditApply.setOrderNo(originalInvoice.getInvoiceNo());
        creditApply = creditNoteService.getCreditApplyRepository().save(creditApply);

        if (amountPaid > 0) {
            CustomerPayment payment = new CustomerPayment();
            payment.setCustomer(originalInvoice.getCustomer());
            payment.setAmount(amountPaid);
            payment.setCashReturned(cashReturned);
            payment.setPaymentMethod(paymentMethod);
            payment.setCashPaidByCustomer(cashByCustomer);
            payment = customerPaymentService.save(payment);

            var paymentApply = new CustomerPaymentApply();
            paymentApply.setOnInvoice(originalInvoice);
            paymentApply.setOrderNo(originalInvoice.getInvoiceNo());
            paymentApply.setAmountApplied(amountPaid);
            paymentApply.setPayment(payment);
            paymentApply = paymentApplyRepository.save(paymentApply);
            transactionService.saveTransactionFor(paymentApply);
            loyaltyPointsTransactionService.saveTransactionFor(paymentApply);
        } else if (amountToRefund > 0) {
            Double remainingCredits = creditNoteService.calculateRemainingCredits(creditNote);
            if (remainingCredits > 0) {
                // Refund remaining amount
                Double creditsRefunded = 0d;
                for (CustomerPaymentApply customerPaymentApplied : originalInvoice.getOrderPayments()) {
                    if (creditsRefunded >= remainingCredits) {
                        break;
                    }

                    Double amount = remainingCredits > customerPaymentApplied.getAmountApplied()
                            ? customerPaymentApplied.getAmountApplied()
                            : remainingCredits;

                    CreditNoteRefund creditNoteRefund = new CreditNoteRefund();
                    creditNoteRefund.setOnInvoice(originalInvoice);
                    creditNoteRefund.setCreditNote(creditNote);
                    creditNoteRefund.setRefundAmount(amount);
                    creditNoteRefund.setRefundedFrom(customerPaymentApplied.getPayment());
                    creditNoteRefund.setDate(LocalDate.now());
                    creditNoteRefund.setRefundMode(paymentMethod);
                    creditNoteRefund.setReferenceNo(originalInvoice.getInvoiceNo());
                    creditNoteRefund.setDescription("Refund against exchage order no " + originalInvoice.getInvoiceNo());
                    try {
                        creditNoteRefund = creditNoteService.getCreditNoteRefundRepository().save(creditNoteRefund);
                        transactionService.saveTransactionFor(creditNoteRefund);
                        loyaltyPointsTransactionService.saveTransactionFor(creditNoteRefund);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    creditsRefunded += amount;
                }
            }
        }

        return _repo.save(originalInvoice);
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
        var originalInvoice = this.findById(invoice.getId()).orElse(null);

        if (Objects.nonNull(originalInvoice)) {
            List<SalesInvoiceItem> itemsToRemove = new ArrayList<>();
            originalInvoice.getItems().forEach(invoiceItem -> {
                boolean found = false;

                for (SalesInvoiceItem item : invoice.getItems()) {
                    if (Objects.equals(invoiceItem.getId(), item.getId())) {
                        found = true;
                        break;
                    }
                }

                if (!found) {
                    itemsToRemove.add(invoiceItem);
                }
            });

            itemsToRemove.forEach(itemToRemove -> {
                InventoryTransaction transaction = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(itemToRemove.getProduct().getId(),
                        InventoryTransactionType.INVENTORY_OUTWARD_INVOICED, itemToRemove.getId(), invoice.getWarehouse().getId());

                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                inventoryTransactionRepository.delete(transaction);
                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            });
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
                    transaction.setCreationDate(LocalDateTime.now());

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

                    inventoryTransactionRepository.save(transaction);
                }
            });
        }
    }

    private void setInvoiceTotals(SalesInvoice invoice) {
        Double subTotal = Math.round(calculateSubTotal(invoice) * 100) / 100d;
        Double tax = Math.round(calculateTax(invoice) * 100) / 100d;
        Double discount = Math.round(calculateDiscount(invoice) * 100) / 100d;
        Double totalAmt = (subTotal - discount) + invoice.getTotalShipping() + tax;

        invoice.setOrderSubTotal(subTotal);
        invoice.setTotalTax(tax);
        invoice.setTotalDiscount(discount);
        invoice.setTotalAmount(totalAmt);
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
