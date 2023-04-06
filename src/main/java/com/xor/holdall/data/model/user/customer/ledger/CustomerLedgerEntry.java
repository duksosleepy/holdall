package com.xor.holdall.data.model.user.customer.ledger;

import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.time.LocalDateTime;

public class CustomerLedgerEntry implements Serializable {

    @Nullable
    private LocalDateTime date;

    @Nonnull
    private CLETransactionType transactionType;

    @Nullable
    private String paymentId;

    @Nullable
    private String invoiceNo;

    @Nullable
    private String orderNo;

    @Nullable
    private String description;

    @Nullable
    private Double amount;

    @Nullable
    private Double payment;

    @Nonnull
    private Double balance;

    public LocalDateTime getDate() {
        return this.date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public CLETransactionType getTransactionType() {
        return this.transactionType;
    }

    public void setTransactionType(CLETransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public String getPaymentId() {
        return this.paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getInvoiceNo() {
        return this.invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getAmount() {
        return this.amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getPayment() {
        return this.payment;
    }

    public void setPayment(Double payment) {
        this.payment = payment;
    }

    public Double getBalance() {
        return this.balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
