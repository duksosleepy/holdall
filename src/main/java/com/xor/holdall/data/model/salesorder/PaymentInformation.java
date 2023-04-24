package com.xor.holdall.data.model.salesorder;

import com.xor.holdall.data.model.salesorder.payments.PaymentMethod;

import javax.annotation.Nonnull;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotNull;

@Embeddable
public class PaymentInformation {

    @Nonnull
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod = PaymentMethod.INSTAMOJO;

    @Nonnull
    @NotNull
    private String orderId = "";

    @Nonnull
    @NotNull
    private String instrumentType = "";

    @Nonnull
    @NotNull
    private String billingInstrumentType = "";

    @Nonnull
    @NotNull
    private String razorPayPaymentId = "";

    @Nonnull
    @NotNull
    private String razorpaySignature = "";

    @Nonnull
    @NotNull
    private String reason = "";

    @Nonnull
    @NotNull
    private String paymentURL = "";

    @Nonnull
    @NotNull
    private Double amountReceived = 0d;

    public PaymentMethod getPaymentMethod() {
        return this.paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getOrderId() {
        return this.orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getInstrumentType() {
        return this.instrumentType;
    }

    public void setInstrumentType(String instrumentType) {
        this.instrumentType = instrumentType;
    }

    public String getBillingInstrumentType() {
        return this.billingInstrumentType;
    }

    public void setBillingInstrumentType(String billingInstrumentType) {
        this.billingInstrumentType = billingInstrumentType;
    }

    public String getRazorPayPaymentId() {
        return this.razorPayPaymentId;
    }

    public void setRazorPayPaymentId(String razorPayPaymentId) {
        this.razorPayPaymentId = razorPayPaymentId;
    }

    public String getRazorpaySignature() {
        return this.razorpaySignature;
    }

    public void setRazorpaySignature(String razorpaySignature) {
        this.razorpaySignature = razorpaySignature;
    }

    public String getReason() {
        return this.reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPaymentURL() {
        return paymentURL;
    }

    public void setPaymentURL(String paymentURL) {
        this.paymentURL = paymentURL;
    }

    public Double getAmountReceived() {
        return this.amountReceived;
    }

    public void setAmountReceived(Double amountReceived) {
        this.amountReceived = amountReceived;
    }

}
