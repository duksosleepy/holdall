package com.xor.holdall.data.model.salesorder.creditnote;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CreditNoteRefund extends AbstractEntity implements HasRestConnectionExternalData {

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "refun_on_order_id", nullable = true)
    private SalesOrder onOrder;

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

    private String refundMode;

    private String referenceNo;

    private String description;

    @JsonIgnore
    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "credit_note_refund_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public SalesOrder getOnOrder() {
        return this.onOrder;
    }

    public void setOnOrder(SalesOrder onOrder) {
        this.onOrder = onOrder;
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

    public String getRefundMode() {
        return this.refundMode;
    }

    public void setRefundMode(String refundMode) {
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

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }
}
