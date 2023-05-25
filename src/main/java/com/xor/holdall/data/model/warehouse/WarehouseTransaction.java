package com.xor.holdall.data.model.warehouse;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class WarehouseTransaction extends AbstractEntity {

    @NotNull
    private double amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    private WarehouseTransactionType transactionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    private WarehouseTransactionMode transactionMode;

    @NotNull
    @ManyToOne
    private Warehouse warehouse;

    @NotNull
    private long referenceId;

    @Nonnull
    @Column(columnDefinition = "text default ''", nullable = false)
    private String notes = "";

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

    public WarehouseTransactionMode getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(WarehouseTransactionMode transactionMode) {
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
}
