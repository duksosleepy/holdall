package com.xor.holdall.data.model.inventory.inventoryrequestshipment;


import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequestItem;
import com.xor.holdall.data.model.product.Product;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
public class InventoryRequestReceiveItem extends AbstractEntity {
    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private double quantityReceived;

    private double quantityDamaged;
    private double quantityMissing;

    @ManyToOne
    private InventoryRequestShipmentItem shipmentItem;

    private String reason;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public double getQuantityReceived() {
        return quantityReceived;
    }

    public void setQuantityReceived(double quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public double getQuantityDamaged() {
        return quantityDamaged;
    }

    public void setQuantityDamaged(double quantityDamaged) {
        this.quantityDamaged = quantityDamaged;
    }

    public double getQuantityMissing() {
        return quantityMissing;
    }

    public void setQuantityMissing(double quantityMissing) {
        this.quantityMissing = quantityMissing;
    }

    public InventoryRequestShipmentItem getShipmentItem() {
        return shipmentItem;
    }

    public void setShipmentItem(InventoryRequestShipmentItem shipmentItem) {
        this.shipmentItem = shipmentItem;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
