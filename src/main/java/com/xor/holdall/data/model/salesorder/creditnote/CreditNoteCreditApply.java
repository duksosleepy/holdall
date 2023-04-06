package com.xor.holdall.data.model.salesorder.creditnote;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.salesorder.SalesOrder;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
public class CreditNoteCreditApply extends AuditableEntity {

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "applied_on_order_id", nullable = true)
    private SalesOrder appliedOnOrder;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "credit_note_id")
    private CreditNote creditNote;

    private String orderNo;

    private Double amountApplied;

    public SalesOrder getAppliedOnOrder() {
        return this.appliedOnOrder;
    }

    public void setAppliedOnOrder(SalesOrder forOrder) {
        this.appliedOnOrder = forOrder;
    }

    public CreditNote getCreditNote() {
        return this.creditNote;
    }

    public void setCreditNote(CreditNote creditNote) {
        this.creditNote = creditNote;
    }

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Double getAmountApplied() {
        return this.amountApplied;
    }

    public void setAmountApplied(Double amountApplied) {
        this.amountApplied = amountApplied;
    }

}
