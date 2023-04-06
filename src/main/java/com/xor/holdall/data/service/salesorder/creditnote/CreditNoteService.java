package com.xor.holdall.data.service.salesorder.creditnote;

import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.postal.PostalState;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteItem;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.repository.salesorder.creditnote.CreditNoteCreditApplyRepository;
import com.xor.holdall.data.repository.salesorder.creditnote.CreditNoteRefundRepository;
import com.xor.holdall.data.repository.salesorder.creditnote.CreditNoteRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

@Service
public class CreditNoteService extends AbstractEntityFilterableCrudService<CreditNote, String> {

    private final CreditNoteRepository _repo;
    private final CreditNoteCreditApplyRepository creditApplyRepository;
    private final CreditNoteRefundRepository creditNoteRefundRepository;

    public CreditNoteService(CreditNoteRepository repo, CreditNoteCreditApplyRepository creditApplyRepository,
            CreditNoteRefundRepository creditNoteRefundRepository) {
        super(repo);
        this._repo = repo;
        this.creditApplyRepository = creditApplyRepository;
        this.creditNoteRefundRepository = creditNoteRefundRepository;

        addBeforeSaveNewCallback(this::beforeSaveNew);
    }

    private void beforeSaveNew(CreditNote creditNote) {
        if (StringUtils.isEmpty(creditNote.getCreditNoteNo())) {
            creditNote.setCreditNoteNo(("PTSR2223-" + (_repo.count() + 1)));

            Double subTotal = Math.round(caculateSubTotal(creditNote) * 100) / 100d;
            Double tax = Math.round(calculateTax(creditNote) * 100) / 100d;
            Double discount = Math.round(caculateDiscount(creditNote) * 100) / 100d;
            Double totalAmt = (subTotal - discount) + tax;
            creditNote.setTotalAmount(totalAmt);
        }
    }

    private Double caculateSubTotal(CreditNote creditNote) {
        Double subTotal = 0d;
        Iterator<CreditNoteItem> iterator = creditNote.getItems().iterator();
        while (iterator.hasNext()) {
            CreditNoteItem item = iterator.next();
            subTotal += this.caculateSubTotal(item);
        }

        return subTotal;
    }

    private Double caculateSubTotal(CreditNoteItem creditNoteItem) {
        return creditNoteItem.getPrice() * creditNoteItem.getQuantity();
    }

    private Double caculateDiscount(CreditNote creditNote) {
        Double subTotal = 0d;
        Iterator<CreditNoteItem> iterator = creditNote.getItems().iterator();
        while (iterator.hasNext()) {
            CreditNoteItem item = iterator.next();
            subTotal += this.calculateDiscount(item);
        }

        return subTotal;
    }

    private Double calculateDiscount(CreditNoteItem creditNoteItem) {
        return (creditNoteItem.getPrice() * (creditNoteItem.getDiscount() / 100)) * creditNoteItem.getQuantity();
    }

    private Double calculateTax(CreditNote creditNote) {
        PostalState billingState = creditNote.getForReturn().getForOrder().getBillingAddress().getState();
        if (billingState != PostalState.MAHARASHTRA) {
            return caculateIGST(creditNote);
        } else {
            Map<Double, Double> totalsMap = getTotals(creditNote);
            Double finalTax = 0d;

            Iterator<Entry<Double, Double>> iterator = totalsMap.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry<Double, Double> entry = iterator.next();
                Double taxPercent = entry.getKey() / 2;
                Double halfTax = (entry.getValue() * (taxPercent / 100));
                Double taxAmount = Math.round(halfTax * 100) / 100d;
                finalTax += (taxAmount * 2);
            }

            return finalTax;
        }
    }

    private Map<Double, Double> getTotals(CreditNote creditNote) {
        Map<Double, Double> totalsMap = new HashMap<>();
        Iterator<CreditNoteItem> iterator = creditNote.getItems().iterator();

        while (iterator.hasNext()) {
            CreditNoteItem item = iterator.next();
            Double itemTotal = totalsMap.get(item.getTax());
            Double price = item.getPrice() - (item.getPrice() * (item.getDiscount() / 100));
            if (Objects.nonNull(itemTotal)) {
                itemTotal += price * item.getQuantity();
            } else {
                itemTotal = price * item.getQuantity();
            }

            totalsMap.put(item.getTax(), itemTotal);
        }

        return totalsMap;
    }

    private Double caculateIGST(CreditNote creditNote) {
        Double totalTax = 0d;
        Iterator<CreditNoteItem> iterator = creditNote.getItems().iterator();
        while (iterator.hasNext()) {
            CreditNoteItem item = iterator.next();
            totalTax += this.calculateTax(item);
        }

        return totalTax;
    }

    private Double calculateTax(CreditNoteItem creditNoteItem) {
        return ((creditNoteItem.getPrice() - calculateDiscountSingle(creditNoteItem)) * (creditNoteItem.getTax() / 100))
                * creditNoteItem.getQuantity();
    }

    private Double calculateDiscountSingle(CreditNoteItem creditNoteItem) {
        return (creditNoteItem.getPrice() * (creditNoteItem.getSoItem().getDiscount() / 100));
    }

    public CreditNote findByForOrderId(Long orignalOrderId) {
        var returns = _repo.findByForReturnForOrderId(orignalOrderId);
        if (CollectionUtils.isNotEmpty(returns)) {
            return returns.get(0);
        }

        return null;
    }

    public Double calculateRemainingCredits(CreditNote creditNote) {
        Double remainingCredits = creditNote.getTotalAmount();
        var appliedOn = creditApplyRepository.findAllByCreditNoteId(creditNote.getId());
        for (CreditNoteCreditApply creditNoteApply : appliedOn) {
            remainingCredits -= creditNoteApply.getAmountApplied();
        }

        var refunds = creditNoteRefundRepository.findAllByCreditNoteId(creditNote.getId());
        for (CreditNoteRefund creditNoteRefund : refunds) {
            remainingCredits -= creditNoteRefund.getRefundAmount();
        }

        return Math.round(remainingCredits * 100) / 100d;
    }

    public CreditNoteCreditApplyRepository getCreditApplyRepository() {
        return this.creditApplyRepository;
    }

    public CreditNoteRefundRepository getCreditNoteRefundRepository() {
        return this.creditNoteRefundRepository;
    }
}
