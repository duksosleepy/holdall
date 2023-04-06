package com.xor.holdall.data.model.salesorder.payments;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "id", "customer.firstName", "customer.username",
        "customer.mobileNo" }, defaultSortProperties = {
                "creationDate" }, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy" })
public class CustomerPayment extends AuditableEntity implements HasRestConnectionExternalData {

    @JsonIgnore
    @NotNull
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    private String customerPaymentNo;

    private LocalDateTime paymentReceviedAt = LocalDateTime.now();

    @NotBlank
    private String paymentId = "";

    private String paymentSignature = "";

    @Nonnull
    @NotNull
    private String paymentURL = "";

    @NotBlank
    private String currency = "INR";

    @NotNull
    @Min(value = 0)
    private Double amount;

    @NotNull
    @Min(value = 0)
    private Double fees;

    @NotNull
    @Min(value = 0)
    private Double totalTaxes;

    @NotBlank
    private String instrumentType;

    @NotBlank
    private String billingInstrument;

    private String payoutURL = "";

    @Nonnull
    @NotNull
    private String paymentMethod = "";

    @NotNull
    @Enumerated(EnumType.STRING)
    private CustomerPaymentStatus payoutStatus = CustomerPaymentStatus.PENDING_PAYOUT;

    @NotNull
    @OneToMany(mappedBy = "payment")
    private Set<CustomerPaymentApply> appliedOn = new HashSet<>();

    @Nullable
    @OneToMany(mappedBy = "payment")
    private Set<CustomerPaymentRefund> refunds = new HashSet<>();

    @JsonIgnore
    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "customer_payment_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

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

    public LocalDateTime getPaymentReceviedAt() {
        return this.paymentReceviedAt;
    }

    public void setPaymentReceviedAt(LocalDateTime paymentReceviedAt) {
        this.paymentReceviedAt = paymentReceviedAt;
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

    public String getPaymentMethod() {
        return this.paymentMethod;
    }

    public void setPaymentMethod(@Nonnull String paymentMethod) {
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

    public Double getFees() {
        return this.fees;
    }

    public void setFees(Double fees) {
        this.fees = fees;
    }

    public Double getTotalTaxes() {
        return this.totalTaxes;
    }

    public void setTotalTaxes(Double totalTaxes) {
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

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

}
