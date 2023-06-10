package com.xor.holdall.data.service.user.customer.loyaltypoints;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransaction;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransactionType;
import com.xor.holdall.data.repository.settings.ApplicationSettingsRepository;
import com.xor.holdall.data.repository.customer.loyaltypoints.LoyaltyPointsTransactionRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class LoyaltyPointsTransactionService extends AbstractEntityFilterableCrudService<LoyaltyPointTransaction, String> {

    private final ApplicationSettingsRepository settingsRepository;

    protected LoyaltyPointsTransactionService(LoyaltyPointsTransactionRepository repo,
                                              ApplicationSettingsRepository settingsRepository) {
        super(repo);
        this.settingsRepository = settingsRepository;
    }

    public void saveTransactionFor(CustomerPaymentApply paymentApply) {
        var settingsList = CommonUtils.iterableToList(settingsRepository.findAll());
        if (CollectionUtils.isEmpty(settingsList)) {
            return;
        }
        var settings = settingsList.get(0);
        if (Objects.isNull(settings)) {
            return;
        }

        if (!settings.isEnableLoyaltyProgram()) {
            return;
        }


        Double conversionRate = settings.getLoyaltyPointsConversionForCustomer();
        if (Objects.isNull(conversionRate) || conversionRate <= 0D) {
            return;
        }

        double points = paymentApply.getAmountApplied() * conversionRate;
        this.createTransaction(LoyaltyPointTransactionType.CREDIT, points, paymentApply.getId(), paymentApply.getPayment().getCustomer());
    }

    public void saveTransactionFor(CustomerPaymentRefund paymentRefund) {
        var settingsList = CommonUtils.iterableToList(settingsRepository.findAll());
        if (CollectionUtils.isEmpty(settingsList)) {
            return;
        }
        var settings = settingsList.get(0);
        if (Objects.isNull(settings)) {
            return;
        }

        if (!settings.isEnableLoyaltyProgram()) {
            return;
        }


        Double conversionRate = settings.getLoyaltyPointsConversionForCustomer();
        if (Objects.isNull(conversionRate) || conversionRate <= 0D) {
            return;
        }

        double points = paymentRefund.getRefundAmount() * conversionRate;
        this.createTransaction(LoyaltyPointTransactionType.DEBIT, points, paymentRefund.getId(), paymentRefund.getPayment().getCustomer());
    }

    public void saveTransactionFor(CreditNoteRefund creditNoteRefund) {
        var settingsList = CommonUtils.iterableToList(settingsRepository.findAll());
        if (CollectionUtils.isEmpty(settingsList)) {
            return;
        }
        var settings = settingsList.get(0);
        if (Objects.isNull(settings)) {
            return;
        }

        if (!settings.isEnableLoyaltyProgram()) {
            return;
        }


        Double conversionRate = settings.getLoyaltyPointsConversionForCustomer();
        if (Objects.isNull(conversionRate) || conversionRate <= 0D) {
            return;
        }

        double points = creditNoteRefund.getRefundAmount() * conversionRate;
        this.createTransaction(LoyaltyPointTransactionType.DEBIT, points, creditNoteRefund.getId(), creditNoteRefund.getRefundedFrom().getCustomer());
    }

    public void createTransaction(LoyaltyPointTransactionType type, Double points, long referenceId, Customer customer) {
        LoyaltyPointTransaction transaction = new LoyaltyPointTransaction();
        transaction.setTransactionType(type);
        transaction.setPoints(points);
        transaction.setReferenceId(referenceId);
        transaction.setApprovalStatus(ApprovalStatus.APPROVED);
        transaction.setCustomer(customer);

        save(transaction);
    }
}
