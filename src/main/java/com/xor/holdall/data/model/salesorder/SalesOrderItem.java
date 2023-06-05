package com.xor.holdall.data.model.salesorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.postal.PostalDistrict;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
public class SalesOrderItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_group_id")
    private ProductGroup product;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "product_variation_id")
    private ProductVariation variation;

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "purchased_product_id")
    private Product purchasedProduct;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private double quantityPackaged = 0d;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private double quantityShipped = 0d;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private double quantityRefunded = 0d;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private double quantityReturned = 0d;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    private SalesOrder order;

    private Double price;

    private Double tax;

    private Double discount;

    private String couponCodeApplied;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double refundedQuantity = 0d;

    @Transient
    private Double newRefundedQuantity = 0d;

    private String refundReason;

    @Transient
    @Nullable
    private PostalDistrict billingState;

    @Transient
    private String productName;

    public String getProductName() {
        if (variation != null) {
            return variation.getName();
        } else {
            return product.getName();
        }
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public ProductGroup getProduct() {
        return this.product;
    }

    public void setProduct(ProductGroup product) {
        this.product = product;
        this.productName = product.getName();
    }

    public Product getPurchasedProduct() {
        return purchasedProduct;
    }

    public void setPurchasedProduct(Product purchasedProduct) {
        this.purchasedProduct = purchasedProduct;
    }

    @Nullable
    public ProductVariation getVariation() {
        return this.variation;
    }

    public void setVariation(ProductVariation variation) {
        this.variation = variation;
        if (variation != null) {
            this.productName = variation.getName();
        }
    }

    public Double getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public double getQuantityPackaged() {
        return quantityPackaged;
    }

    public void setQuantityPackaged(double quantityPackaged) {
        this.quantityPackaged = quantityPackaged;
    }

    public double getQuantityShipped() {
        return quantityShipped;
    }

    public void setQuantityShipped(double quantityShipped) {
        this.quantityShipped = quantityShipped;
    }

    public double getQuantityRefunded() {
        return quantityRefunded;
    }

    public void setQuantityRefunded(double quantityRefunded) {
        this.quantityRefunded = quantityRefunded;
    }

    public double getQuantityReturned() {
        return quantityReturned;
    }

    public void setQuantityReturned(double quantityReturned) {
        this.quantityReturned = quantityReturned;
    }

    public SalesOrder getOrder() {
        return this.order;
    }

    public void setOrder(SalesOrder order) {
        this.order = order;
    }

    public Double getSalePrice() {
        return this.price - (this.price * getDiscount() / 100);
    }

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getTax() {
        return this.tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public Double getDiscount() {
        return Objects.isNull(this.discount) ? 0d : this.discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public String getCouponCodeApplied() {
        return couponCodeApplied;
    }

    public void setCouponCodeApplied(String couponCodeApplied) {
        this.couponCodeApplied = couponCodeApplied;
    }

    public Double getRefundedQuantity() {
        return this.refundedQuantity;
    }

    public void setRefundedQuantity(Double refundedQuantity) {
        this.refundedQuantity = refundedQuantity;
    }

    public Double getNewRefundedQuantity() {
        return this.newRefundedQuantity;
    }

    public void setNewRefundedQuantity(Double newRefundedQuantity) {
        this.newRefundedQuantity = newRefundedQuantity;
    }

    public String getRefundReason() {
        return this.refundReason;
    }

    public void setRefundReason(String refundReason) {
        this.refundReason = refundReason;
    }

    public PostalDistrict getBillingState() {
        return Objects.nonNull(getOrder()) && Objects.nonNull(getOrder().getBillingAddress())
                ? getOrder().getBillingAddress().getWard().getLevel().getDistrict()
                : this.billingState;
    }

    public void setBillingState(PostalDistrict billingState) {
        this.billingState = billingState;
    }

    public Double calculateNetTotal() {
        double finalQuantity = this.calculateFinalQuantity();
        return finalQuantity * getPrice();
    }

    public double calculateFinalQuantity() {
        return getQuantity() - getQuantityRefunded() - getQuantityReturned();
    }
}