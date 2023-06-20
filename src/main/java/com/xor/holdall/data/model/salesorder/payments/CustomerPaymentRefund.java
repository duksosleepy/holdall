package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.settings.PaymentMethod;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Entity
public class CustomerPaymentRefund extends AuditableEntity {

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

    private Double refundAmount;

    @Nonnull
    @NotNull
    @ManyToOne
    private PaymentMethod refundMode;

    private String referenceNo;

    private String description;

    private double cashPaidToCustomer;

    private double cashReturned;

    private String paymentGatewayRefundId;

    @ManyToOne
    @JoinColumn(name = "return_reason_id")
    private SalesReturnReason returnReason;

    @ManyToOne
    @JoinColumn(name = "customer_payment_id")
    private CustomerPayment payment;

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

    public Double getRefundAmount() {
        return this.refundAmount;
    }

    public void setRefundAmount(Double refundAmount) {
        this.refundAmount = refundAmount;
    }

    public PaymentMethod getRefundMode() {
        return this.refundMode;
    }

    public void setRefundMode(PaymentMethod refundMode) {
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

    public double getCashPaidToCustomer() {
        return cashPaidToCustomer;
    }

    public void setCashPaidToCustomer(double cashPaidToCustomer) {
        this.cashPaidToCustomer = cashPaidToCustomer;
    }

    public double getCashReturned() {
        return cashReturned;
    }

    public void setCashReturned(double cashReturned) {
        this.cashReturned = cashReturned;
    }

    public String getPaymentGatewayRefundId() {
        return this.paymentGatewayRefundId;
    }

    public void setPaymentGatewayRefundId(String paymentGatewayRefundId) {
        this.paymentGatewayRefundId = paymentGatewayRefundId;
    }

    public CustomerPayment getPayment() {
        return this.payment;
    }

    public void setPayment(CustomerPayment payment) {
        this.payment = payment;
    }

    public SalesReturnReason getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(SalesReturnReason returnReason) {
        this.returnReason = returnReason;
    }
}