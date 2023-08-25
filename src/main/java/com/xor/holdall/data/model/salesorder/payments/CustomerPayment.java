package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "customer.firstName", "customer.username",
        "customer.mobileNo"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class CustomerPayment extends AuditableEntity {

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private String customerPaymentNo;

    private LocalDateTime paymentReceivedAt = LocalDateTime.now();

    private String paymentId = "";

    private String paymentSignature = "";

    @Nonnull
    @NotNull
    @Column(columnDefinition = "text default ''")
    private String paymentURL = "";

    private String currency = CommonUtils.currencyFormatter.getCurrency().getCurrencyCode();

    @NotNull(message = "Please enter amount")
    @Min(value = 1, message = "Please enter valid amount")
    private Double amount;

    @Min(value = 0)
    private double cashPaidByCustomer;

    @Min(value = 0)
    private double cashReturned;

    @Min(value = 0)
    private double fees = 0D;

    @Min(value = 0)
    private double totalTaxes = 0D;

    private String instrumentType;

    private String billingInstrument;

    private String payoutURL = "";

    @Nonnull
    @NotNull
    @ManyToOne
    private PaymentMethod paymentMethod;

    @Nullable
    @Enumerated(EnumType.STRING)
    private CustomerPaymentStatus payoutStatus = CustomerPaymentStatus.PENDING_PAYOUT;

    @JsonIgnore
    @NotNull
    @OneToMany(mappedBy = "payment")
    private Set<CustomerPaymentApply> appliedOn = new HashSet<>();

    @JsonIgnore
    @Nullable
    @OneToMany(mappedBy = "payment")
    private Set<CustomerPaymentRefund> refunds = new HashSet<>();

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public String getCustomerPaymentNo() {
        return this.customerPaymentNo;
    }

    public void setCustomerPaymentNo(String customerPaymentNo) {
        this.customerPaymentNo = customerPaymentNo;
    }

    public LocalDateTime getPaymentReceivedAt() {
        return this.paymentReceivedAt;
    }

    public void setPaymentReceivedAt(LocalDateTime paymentReceviedAt) {
        this.paymentReceivedAt = paymentReceviedAt;
    }

    public String getPaymentId() {
        return this.paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getPaymentSignature() {
        return this.paymentSignature;
    }

    public void setPaymentSignature(String paymentSignature) {
        this.paymentSignature = paymentSignature;
    }

    public String getPaymentURL() {
        return this.paymentURL;
    }

    public void setPaymentURL(@Nonnull String paymentURL) {
        this.paymentURL = paymentURL;
    }

    @Nonnull
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(@Nonnull PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public Set<CustomerPaymentApply> getAppliedOn() {
        return this.appliedOn;
    }

    public void setAppliedOn(Set<CustomerPaymentApply> appliedOn) {
        this.appliedOn = appliedOn;
    }

    public Set<CustomerPaymentRefund> getRefunds() {
        return this.refunds;
    }

    public void setRefunds(Set<CustomerPaymentRefund> refunds) {
        this.refunds = refunds;
    }

    public String getCurrency() {
        return this.currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Double getAmount() {
        return this.amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public double getCashPaidByCustomer() {
        return cashPaidByCustomer;
    }

    public void setCashPaidByCustomer(double cashPaidByCustomer) {
        this.cashPaidByCustomer = cashPaidByCustomer;
    }

    public double getCashReturned() {
        return cashReturned;
    }

    public void setCashReturned(double cashReturned) {
        this.cashReturned = cashReturned;
    }

    public double getFees() {
        return this.fees;
    }

    public void setFees(double fees) {
        this.fees = fees;
    }

    public double getTotalTaxes() {
        return this.totalTaxes;
    }

    public void setTotalTaxes(double totalTaxes) {
        this.totalTaxes = totalTaxes;
    }

    public String getInstrumentType() {
        return this.instrumentType;
    }

    public void setInstrumentType(String instrumentType) {
        this.instrumentType = instrumentType;
    }

    public String getBillingInstrument() {
        return this.billingInstrument;
    }

    public void setBillingInstrument(String billingInstrument) {
        this.billingInstrument = billingInstrument;
    }

    public String getPayoutURL() {
        return this.payoutURL;
    }

    public void setPayoutURL(String payoutURL) {
        this.payoutURL = payoutURL;
    }

    public CustomerPaymentStatus getPayoutStatus() {
        return this.payoutStatus;
    }

    public void setPayoutStatus(CustomerPaymentStatus payoutStatus) {
        this.payoutStatus = payoutStatus;
    }
}