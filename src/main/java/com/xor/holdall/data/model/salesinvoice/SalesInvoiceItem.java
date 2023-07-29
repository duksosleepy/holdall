package com.xor.holdall.data.model.salesinvoice;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class SalesInvoiceItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @Nonnull
    @Column(nullable = false)
    private Double refundedQuantity = 0d;

    @Nonnull
    @Column(nullable = false)
    private Double exchangedQuantity = 0d;

    @Nullable
    @OneToOne
    @JoinColumn(name = "so_item_id", nullable = true)
    private SalesOrderItem soItem;

    private Double price;

    private Double tax;

    private double discount = 0;

    private double loyaltyPointsDiscount = 0;

    private String couponCodeApplied;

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

    public Double getRefundedQuantity() {
        return refundedQuantity;
    }

    public void setRefundedQuantity(Double refundedQuantity) {
        this.refundedQuantity = refundedQuantity;
    }

    public Double getExchangedQuantity() {
        return exchangedQuantity;
    }

    public void setExchangedQuantity(Double exchangedQuantity) {
        this.exchangedQuantity = exchangedQuantity;
    }

    @Nullable
    public SalesOrderItem getSoItem() {
        return soItem;
    }

    public void setSoItem(@Nullable SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getTax() {
        return tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getLoyaltyPointsDiscount() {
        return loyaltyPointsDiscount;
    }

    public void setLoyaltyPointsDiscount(double pointsDiscount) {
        this.loyaltyPointsDiscount = pointsDiscount;
    }

    public String getCouponCodeApplied() {
        return couponCodeApplied;
    }

    public void setCouponCodeApplied(String couponCodeApplied) {
        this.couponCodeApplied = couponCodeApplied;
    }
}