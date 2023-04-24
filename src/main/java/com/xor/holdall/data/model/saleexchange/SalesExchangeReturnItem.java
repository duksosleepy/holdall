package com.xor.holdall.data.model.saleexchange;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class SalesExchangeReturnItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_group_id")
    private ProductGroup product;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "product_variation_id")
    private ProductVariation variation;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;

    public ProductGroup getProduct() {
        return this.product;
    }

    public void setProduct(ProductGroup product) {
        this.product = product;
    }

    public ProductVariation getVariation() {
        return this.variation;
    }

    public void setVariation(ProductVariation variation) {
        this.variation = variation;
    }

    public Double getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public SalesOrderItem getSoItem() {
        return this.soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }
}