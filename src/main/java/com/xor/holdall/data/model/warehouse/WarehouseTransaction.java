package com.xor.holdall.data.model.warehouse;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.settings.PaymentMethod;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "notes"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class WarehouseTransaction extends AbstractEntity {

    @Nonnull
    private String billNo;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String nameOfReceiver;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String address;

    @NotNull
    @Min(value = 1, message = "Please enter valid transaction amount")
    private double amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    private WarehouseTransactionType transactionType;

    @Nullable
    @Enumerated(EnumType.STRING)
    private WarehouseTransactionChannel transactionChannel;

    @NotNull
    @ManyToOne
    private PaymentMethod transactionMode;

    @Nullable
    @ManyToOne
    @JoinColumn(nullable = false)
    private Warehouse warehouse;

    @NotNull
    private long referenceId;

    @Nonnull
    @Column(columnDefinition = "text default ''", nullable = false)
    private String notes = "";

    private LocalDateTime creationDate = LocalDateTime.now();

    @Nullable
    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private AppUser createdBy;

    @Transient
    @JsonProperty("credit")
    private Double credit;

    @Transient
    @JsonProperty("creditFormatted")
    private String creditFormatted;

    @Transient
    @JsonProperty("debitFormatted")
    private String debitFormatted;

    @Nonnull
    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(@Nonnull String billNo) {
        this.billNo = billNo;
    }

    @Nonnull
    public String getNameOfReceiver() {
        return nameOfReceiver;
    }

    public void setNameOfReceiver(@Nonnull String nameOfReceiver) {
        this.nameOfReceiver = nameOfReceiver;
    }

    @Nonnull
    public String getAddress() {
        return address;
    }

    public void setAddress(@Nonnull String address) {
        this.address = address;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public WarehouseTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(WarehouseTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    @Nullable
    public WarehouseTransactionChannel getTransactionChannel() {
        return transactionChannel;
    }

    public void setTransactionChannel(@Nullable WarehouseTransactionChannel transactionChannel) {
        this.transactionChannel = transactionChannel;
    }

    public PaymentMethod getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(PaymentMethod transactionMode) {
        this.transactionMode = transactionMode;
    }

    @Nullable
    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(@Nullable Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(long referenceId) {
        this.referenceId = referenceId;
    }

    @Nonnull
    public String getNotes() {
        return notes;
    }

    public void setNotes(@Nonnull String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    @Nonnull
    public AppUser getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(@Nonnull AppUser createdBy) {
        this.createdBy = createdBy;
    }

    public Double getCredit() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.CREDIT) ? getAmount() : 0d);
    }

    public void setCredit(Double credit) {
        this.credit = credit;
    }

    public String getCreditFormatted() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.CREDIT) ? CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(getAmount())) : "0");
    }

    public void setCreditFormatted(String creditFormatted) {
        this.creditFormatted = creditFormatted;
    }

    public String getDebitFormatted() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.DEBIT) ? ("-" + CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(getAmount()))) : "0");
    }

    public void setDebitFormatted(String debitFormatted) {
        this.debitFormatted = debitFormatted;
    }
}
