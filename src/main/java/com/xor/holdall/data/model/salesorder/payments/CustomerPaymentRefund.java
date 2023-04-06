package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.SalesOrder;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CustomerPaymentRefund extends AuditableEntity implements HasRestConnectionExternalData {

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "refun_on_order_id", nullable = true)
    private SalesOrder onOrder;

    private Double refundAmount;

    private String refundMode;

    private String referenceNo;

    private String description;

    private String paymentGatewayRefundId;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "customer_payment_id")
    private CustomerPayment payment;

    @JsonIgnore
    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "customer_payment_refund_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public SalesOrder getOnOrder() {
        return this.onOrder;
    }

    public void setOnOrder(SalesOrder onOrder) {
        this.onOrder = onOrder;
    }

    public Double getRefundAmount() {
        return this.refundAmount;
    }

    public void setRefundAmount(Double refundAmount) {
        this.refundAmount = refundAmount;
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

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

}
