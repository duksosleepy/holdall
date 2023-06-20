package com.xor.holdall.data.model.warehouse;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.settings.PaymentMethod;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "notes"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class WarehouseTransaction extends AbstractEntity {

    @NotNull
    private double amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    private WarehouseTransactionType transactionType;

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

    @Transient
    @JsonProperty("credit")
    private Double credit;

    @Transient
    @JsonProperty("creditFormatted")
    private String creditFormatted;

    @Transient
    @JsonProperty("debitFormatted")
    private String debitFormatted;

    private LocalDateTime creationDate = LocalDateTime.now();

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

    public PaymentMethod getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(PaymentMethod transactionMode) {
        this.transactionMode = transactionMode;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(long referenceId) {
        this.referenceId = referenceId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Double getCredit() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.CREDIT) ? getAmount() : 0d) ;
    }

    public void setCredit(Double credit) {
        this.credit = credit;
    }

    public String getCreditFormatted() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.CREDIT) ? CommonUtils.formatToCurrency(getAmount()) : "0") ;
    }

    public void setCreditFormatted(String creditFormatted) {
        this.creditFormatted = creditFormatted;
    }

    public String getDebitFormatted() {
        return (Objects.equals(getTransactionType(), WarehouseTransactionType.DEBIT) ? ("-" + CommonUtils.formatToCurrency(getAmount())) : "0") ;
    }

    public void setDebitFormatted(String debitFormatted) {
        this.debitFormatted = debitFormatted;
    }
}
