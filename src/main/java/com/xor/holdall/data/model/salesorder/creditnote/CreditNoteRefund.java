package com.xor.holdall.data.model.salesorder.creditnote;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.settings.PaymentMethod;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
public class CreditNoteRefund extends AbstractEntity {

    @JsonIgnore
    @Nullable
    @ManyToOne
    @JoinColumn(name = "refun_on_order_id", nullable = true)
    private SalesOrder onOrder;

    @JsonIgnore
    @Nullable
    @ManyToOne
    @JoinColumn(name = "refun_on_invoice_id", nullable = true)
    private SalesInvoice onInvoice;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "credit_note_id")
    private CreditNote creditNote;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "refunded_from", nullable = true)
    private CustomerPayment refundedFrom;

    private Double refundAmount;

    private LocalDate date;

    @Nonnull
    @ManyToOne
    private PaymentMethod refundMode;

    private String referenceNo;

    private String description;

    public SalesOrder getOnOrder() {
        return this.onOrder;
    }

    public void setOnOrder(SalesOrder onOrder) {
        this.onOrder = onOrder;
    }

    public SalesInvoice getOnInvoice() {
        return onInvoice;
    }

    public void setOnInvoice(SalesInvoice onInvoice) {
        this.onInvoice = onInvoice;
    }

    public CreditNote getCreditNote() {
        return this.creditNote;
    }

    public void setCreditNote(CreditNote creditNote) {
        this.creditNote = creditNote;
    }

    public CustomerPayment getRefundedFrom() {
        return this.refundedFrom;
    }

    public void setRefundedFrom(CustomerPayment refundedFrom) {
        this.refundedFrom = refundedFrom;
    }

    public Double getRefundAmount() {
        return this.refundAmount;
    }

    public void setRefundAmount(Double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public LocalDate getDate() {
        return this.date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Nonnull
    public PaymentMethod getRefundMode() {
        return refundMode;
    }

    public void setRefundMode(@Nonnull PaymentMethod refundMode) {
        this.refundMode = refundMode;
    }

    public String getReferenceNo() {
        return this.referenceNo;
    }

    public void setReferenceNo(String referenceNo) {
        this.referenceNo = referenceNo;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
