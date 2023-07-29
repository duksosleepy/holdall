package com.xor.holdall.data.model.inventory.damagedtransfer;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

@Entity
public class DamagedTransferItem extends AbstractEntity {
    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }
}
