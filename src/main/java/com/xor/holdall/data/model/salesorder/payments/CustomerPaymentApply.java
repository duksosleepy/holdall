package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.salesorder.SalesOrder;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
public class CustomerPaymentApply extends AuditableEntity {

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "applied_on_order_id", nullable = true)
    private SalesOrder onOrder;

    @NotNull
    private String orderNo = "";

    private Double amountApplied;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "customer_payment_id")
    private CustomerPayment payment;

    public SalesOrder getOnOrder() {
        return this.onOrder;
    }

    public void setOnOrder(SalesOrder forOrder) {
        this.onOrder = forOrder;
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
