package com.xor.holdall.data.model.inventory;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.persistence.*;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class InventoryTransaction extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    private InventoryTransactionType transactionType;

    @Nonnull
    @NotNull
    private Long referenceId;

    @NotNull
    @ManyToOne
    private Warehouse warehouse;

    @NotNull
    @Min(1)
    private Double quantity;

    @NotNull
    private LocalDateTime creationDate = LocalDateTime.now();

    @NotNull
    @ManyToOne
    @JoinColumn(name = "created_by_id", nullable = false)
    private AppUser createdBy;

    @Transient
    private String transactionTypeFormatted;

    @Nonnull
    public Product getProduct() {
        return product;
    }

    public void setProduct(@Nonnull Product product) {
        this.product = product;
    }

    @Nonnull
    public InventoryTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(@Nonnull InventoryTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    @Nonnull
    public Long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(@Nonnull Long referenceId) {
        this.referenceId = referenceId;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(AppUser createdBy) {
        this.createdBy = createdBy;
    }

    public String getTransactionTypeFormatted() {
        return transactionType.getFormatted();
    }
}
