package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesorder.SalesOrder;

import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
public class CustomerPaymentApply extends AuditableEntity {

    @JsonIgnore
    @Nullable
    @ManyToOne
    @JoinColumn(name = "applied_on_order_id", nullable = true)
    private SalesOrder onOrder;

    @JsonIgnore
    @Nullable
    @ManyToOne
    @JoinColumn(name = "applied_on_invoice_id", nullable = true)
    private SalesInvoice onInvoice;

    @NotNull
    private String orderNo = "";

    private Double amountApplied;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "customer_payment_id")
    private CustomerPayment payment;

    @Nullable
    public SalesOrder getOnOrder() {
        return onOrder;
    }

    public void setOnOrder(@Nullable SalesOrder onOrder) {
        this.onOrder = onOrder;
    }

    @Nullable
    public SalesInvoice getOnInvoice() {
        return onInvoice;
    }

    public void setOnInvoice(@Nullable SalesInvoice onInvoice) {
        this.onInvoice = onInvoice;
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

    public CustomerPayment getPayment() {
        return this.payment;
    }

    public void setPayment(CustomerPayment payment) {
        this.payment = payment;
    }
}
