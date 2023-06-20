package com.xor.holdall.data.model.inventory.inventoryrequest;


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
public class InventoryRequestItem extends AbstractEntity {
    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    private double quantityShipped;

    @Transient
    @JsonProperty("currentAvailableStock")
    private double currentAvailableStock;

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

    public double getQuantityShipped() {
        return quantityShipped;
    }

    public void setQuantityShipped(double quantityShipped) {
        this.quantityShipped = quantityShipped;
    }

    public double getCurrentAvailableStock() {
        return currentAvailableStock;
    }

    public void setCurrentAvailableStock(double currentAvailableStock) {
        this.currentAvailableStock = currentAvailableStock;
    }
}
