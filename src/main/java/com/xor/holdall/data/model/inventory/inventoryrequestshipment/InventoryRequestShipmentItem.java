package com.xor.holdall.data.model.inventory.inventoryrequestshipment;


import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequestItem;
import com.xor.holdall.data.model.product.Product;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;

@Entity
public class InventoryRequestShipmentItem extends AbstractEntity {
    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    private double quantityReceived;

    private double quantityRejected;

    @ManyToOne
    private InventoryRequestItem requestItem;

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

    public double getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(double quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public double getQuantityRejected() {
        return quantityRejected;
    }

    public void setQuantityRejected(double quantityRejected) {
        this.quantityRejected = quantityRejected;
    }

    public InventoryRequestItem getRequestItem() {
        return requestItem;
    }

    public void setRequestItem(InventoryRequestItem requestItem) {
        this.requestItem = requestItem;
    }
}
