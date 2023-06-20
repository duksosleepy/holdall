package com.xor.holdall.data.model.salespackage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import dev.hilla.Nonnull;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class SalesOrderPackageItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;


    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "sales_order_package_id", updatable = false, insertable = false)
    private SalesOrderPackage orderPackage;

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

    public SalesOrderItem getSoItem() {
        return soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    public SalesOrderPackage getOrderPackage() {
        return orderPackage;
    }

    public void setOrderPackage(SalesOrderPackage orderPackage) {
        this.orderPackage = orderPackage;
    }
}