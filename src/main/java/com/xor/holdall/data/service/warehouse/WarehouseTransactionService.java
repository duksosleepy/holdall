package com.xor.holdall.data.service.warehouse;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.daybook.DaybookOpeningData;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseTransactionRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class WarehouseTransactionService extends AbstractEntityFilterableCrudService<WarehouseTransaction, String> {
    private final WarehouseTransactionRepository _repo;

    private final WarehouseRepository warehouseRepository;

    private final PaymentMethodRepository paymentMethodRepository;

    protected WarehouseTransactionService(WarehouseTransactionRepository repo, WarehouseRepository warehouseRepository,
                                          PaymentMethodRepository paymentMethodRepository) {
        super(repo);
        this._repo = repo;
        this.warehouseRepository = warehouseRepository;
        this.paymentMethodRepository = paymentMethodRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
    }

    private void beforeSaveNew(WarehouseTransaction transaction) {
        if (StringUtils.isEmpty(transaction.getBillNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            transaction.setBillNo("HDA-B-" + transaction.getWarehouse().getCode()
                    + "-" + finYearData.getYearInStringFormat() + "-" + (getRepository().count() + 1));
        }
    }

    public List<WarehouseTransaction> getTransactionsForToday(long warehouseId) {
        return _repo.findAllByWarehouseIdAndCreationDateBetween(warehouseId, CommonUtils.getStartOfTheDay(), CommonUtils.getEndOfTheDay());
    }

    public double getTotalCreditForFilters(WarehouseTransactionFilters filters) {
        return getTotalForFiltersAndTransactionType(filters, WarehouseTransactionType.CREDIT);
    }

    public double getTotalDebitForFilters(WarehouseTransactionFilters filters) {
        return getTotalForFiltersAndTransactionType(filters, WarehouseTransactionType.DEBIT);
    }

    public double getTotalForFiltersAndTransactionType(WarehouseTransactionFilters filters, WarehouseTransactionType transactionType) {
        setupFilters(filters);
        filters.setTransactionType(transactionType);

        List<PaymentMethod> paymentMethods = new ArrayList<>();
        if (Objects.isNull(filters.getTransactionMode())) {
            paymentMethods.addAll(CommonUtils.iterableToList(paymentMethodRepository.findAll()));
        } else {
            paymentMethods.add(filters.getTransactionMode());
        }

        List<WarehouseTransactionChannel> channels = new ArrayList<>();
        if (Objects.isNull(filters.getTransactionChannel())) {
            channels.add(WarehouseTransactionChannel.DAYBOOK_TRANSACTION);
            channels.add(WarehouseTransactionChannel.DAYBOOK_OPENING);
            channels.add(WarehouseTransactionChannel.ONLINE_ORDER);
            channels.add(WarehouseTransactionChannel.OFFLINE_INVOICE);
        } else {
            channels.add(filters.getTransactionChannel());
        }

        return _repo.sumForReport(transactionType, paymentMethods, channels, filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
    }


    public List<WarehouseTransaction> getTransactionsByFilters(WarehouseTransactionFilters filters) {
        setupFilters(filters);

        if (Objects.isNull(filters.getTransactionType()) && Objects.isNull(filters.getTransactionMode()) && Objects.isNull(filters.getTransactionChannel())) {
            return _repo.findAllByWarehouseInAndCreationDateBetween(filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.isNull(filters.getTransactionMode()) && Objects.isNull(filters.getTransactionChannel())) {
            return _repo.findAllByTransactionTypeAndWarehouseInAndCreationDateBetween(filters.getTransactionType(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.isNull(filters.getTransactionType()) && Objects.isNull(filters.getTransactionChannel())) {
            return _repo.findAllByTransactionModeAndWarehouseInAndCreationDateBetween(filters.getTransactionMode(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.isNull(filters.getTransactionType()) && Objects.isNull(filters.getTransactionMode())) {
            return _repo.findAllByTransactionChannelAndWarehouseInAndCreationDateBetween(filters.getTransactionChannel(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.nonNull(filters.getTransactionType()) && Objects.nonNull(filters.getTransactionMode()) && Objects.isNull(filters.getTransactionChannel())) {
            return _repo.findAllByTransactionTypeAndTransactionModeAndWarehouseInAndCreationDateBetween(filters.getTransactionType(), filters.getTransactionMode(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.nonNull(filters.getTransactionType()) && Objects.nonNull(filters.getTransactionChannel()) && Objects.isNull(filters.getTransactionMode())) {
            return _repo.findAllByTransactionTypeAndTransactionChannelAndWarehouseInAndCreationDateBetween(filters.getTransactionType(), filters.getTransactionChannel(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        if (Objects.nonNull(filters.getTransactionMode()) && Objects.nonNull(filters.getTransactionChannel()) && Objects.isNull(filters.getTransactionType())) {
            return _repo.findAllByTransactionModeAndTransactionChannelAndWarehouseInAndCreationDateBetween(filters.getTransactionMode(), filters.getTransactionChannel(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
        }

        return _repo.findAllByTransactionTypeAndTransactionModeAndTransactionChannelAndWarehouseInAndCreationDateBetween(filters.getTransactionType(), filters.getTransactionMode(), filters.getTransactionChannel(), filters.getWarehouses(), filters.getStartDate(), filters.getEndDate());
    }

    private void setupFilters(WarehouseTransactionFilters filters) {
        if (Objects.isNull(filters.getStartDate())) {
            filters.setStartDate(LocalDateTime.of(1990, 1, 1, 0, 0));
        }

        if (Objects.isNull(filters.getEndDate())) {
            filters.setEndDate(CommonUtils.getEndOfTheDay());
        }

        if (CollectionUtils.isEmpty(filters.getWarehouses())) {
            filters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }
    }

    public void saveTransactionFor(DaybookOpeningData openingData) {
        var cashMethod = paymentMethodRepository.findByIsCash(true);
        WarehouseTransaction transaction = new WarehouseTransaction();
        transaction.setBillNo("-");
        transaction.setWarehouse(openingData.getWarehouse());
        transaction.setTransactionType(WarehouseTransactionType.CREDIT);
        transaction.setAmount(openingData.getAmount());
        transaction.setTransactionMode(cashMethod);
        transaction.setReferenceId(openingData.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);
        transaction.setNotes("Added " + CommonUtils.formatToCurrency(openingData.getAmount()) + " as opening balance by " + openingData.getCreatedByName());
        transaction.setTransactionChannel(WarehouseTransactionChannel.DAYBOOK_OPENING);
        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
        save(transaction);
    }

    public void updateTransactionFor(DaybookOpeningData openingData) {
        PaymentMethod paymentMethodCash = paymentMethodRepository.findByIsCash(true);
        var transaction = _repo.findByReferenceIdAndTransactionTypeAndTransactionModeAndWarehouseId(openingData.getId(), WarehouseTransactionType.CREDIT, paymentMethodCash, openingData.getWarehouse().getId());
        if (Objects.isNull(transaction)) {
            return;
        }

        transaction.setAmount(openingData.getAmount());
        transaction.setNotes(transaction.getNotes() + " | updated amount by " + openingData.getLastModifiedByName());
        save(transaction);
    }

    public void saveTransactionFor(CustomerPaymentApply paymentApply, WarehouseTransactionChannel channel) {
        WarehouseTransaction transaction = new WarehouseTransaction();
        if (Objects.nonNull(paymentApply.getOnOrder())) {
            transaction.setBillNo(paymentApply.getOnOrder().getOrderNo());
            transaction.setWarehouse(paymentApply.getOnOrder().getWarehouse());
            transaction.setNotes("Received " + CommonUtils.formatToCurrency(paymentApply.getAmountApplied()) + " against " + paymentApply.getOnOrder().getOrderNo() + " from " + paymentApply.getOnOrder().getCustomer().getFullName());
        } else if (Objects.nonNull(paymentApply.getOnInvoice())) {
            transaction.setBillNo(paymentApply.getOnInvoice().getInvoiceNo());
            transaction.setWarehouse(paymentApply.getOnInvoice().getWarehouse());
            transaction.setNotes("Received " + CommonUtils.formatToCurrency(paymentApply.getAmountApplied()) + " against " + paymentApply.getOnInvoice().getInvoiceNo() + " from " + paymentApply.getOnInvoice().getCustomer().getFullName());
        }

        transaction.setTransactionType(WarehouseTransactionType.CREDIT);
        transaction.setAmount(paymentApply.getAmountApplied());
        transaction.setTransactionMode(paymentApply.getPayment().getPaymentMethod());
        transaction.setReferenceId(paymentApply.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);
        transaction.setTransactionChannel(channel);
        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());

        save(transaction);
    }

    public void saveTransactionFor(CustomerPaymentRefund paymentRefund, WarehouseTransactionChannel channel) {
        WarehouseTransaction transaction = new WarehouseTransaction();
        if (Objects.nonNull(paymentRefund.getOnOrder())) {
            transaction.setBillNo(paymentRefund.getOnOrder().getOrderNo());
            transaction.setWarehouse(paymentRefund.getOnOrder().getWarehouse());
            transaction.setNotes("Refunded " + CommonUtils.formatToCurrency(paymentRefund.getRefundAmount()) + " against " + paymentRefund.getOnOrder().getOrderNo() + " to " + paymentRefund.getOnOrder().getCustomer().getFullName());
        } else if (Objects.nonNull(paymentRefund.getOnInvoice())) {
            transaction.setBillNo(paymentRefund.getOnInvoice().getInvoiceNo());
            transaction.setWarehouse(paymentRefund.getOnInvoice().getWarehouse());
            transaction.setNotes("Refunded " + CommonUtils.formatToCurrency(paymentRefund.getRefundAmount()) + " against " + paymentRefund.getOnInvoice().getInvoiceNo() + " to " + paymentRefund.getOnInvoice().getCustomer().getFullName());
        }

        transaction.setTransactionType(WarehouseTransactionType.DEBIT);
        transaction.setAmount(paymentRefund.getRefundAmount());
        transaction.setTransactionMode(paymentRefund.getRefundMode());
        transaction.setReferenceId(paymentRefund.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);
        transaction.setTransactionChannel(channel);
        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());

        save(transaction);
    }

    public void saveTransactionFor(CreditNoteRefund creditNoteRefund, WarehouseTransactionChannel channel) {
        WarehouseTransaction transaction = new WarehouseTransaction();
        if (Objects.nonNull(creditNoteRefund.getOnOrder())) {
            transaction.setBillNo(creditNoteRefund.getOnOrder().getOrderNo());
            transaction.setWarehouse(creditNoteRefund.getOnOrder().getWarehouse());
            transaction.setNotes("Refunded " + CommonUtils.formatToCurrency(creditNoteRefund.getRefundAmount()) + " against " + creditNoteRefund.getOnOrder().getOrderNo() + " to " + creditNoteRefund.getOnOrder().getCustomer().getFullName());
        } else if (Objects.nonNull(creditNoteRefund.getOnInvoice())) {
            transaction.setBillNo(creditNoteRefund.getOnInvoice().getInvoiceNo());
            transaction.setWarehouse(creditNoteRefund.getOnInvoice().getWarehouse());
            transaction.setNotes("Refunded " + CommonUtils.formatToCurrency(creditNoteRefund.getRefundAmount()) + " against " + creditNoteRefund.getOnInvoice().getInvoiceNo() + " to " + creditNoteRefund.getOnInvoice().getCustomer().getFullName());
        }

        transaction.setTransactionType(WarehouseTransactionType.DEBIT);
        transaction.setAmount(creditNoteRefund.getRefundAmount());
        transaction.setTransactionMode(creditNoteRefund.getRefundMode());
        transaction.setReferenceId(creditNoteRefund.getId());
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);
        transaction.setTransactionChannel(channel);
        transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());

        save(transaction);
    }
}
