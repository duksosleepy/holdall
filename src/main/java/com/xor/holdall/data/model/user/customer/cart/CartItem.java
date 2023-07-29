package com.xor.holdall.data.model.user.customer.cart;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
public class CartItem extends AbstractEntity {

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

    private Double discount;

    private String couponCodeApplied;

    private double loyaltyPointsDiscount = 0;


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

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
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

    @Override
    public boolean equals(Object other) {
        if (other instanceof CartItem) {
            if (Objects.equals(this.getProduct().getId(), ((CartItem) other).getProduct().getId())) {
                if (Objects.isNull(this.variation) && Objects.isNull(((CartItem) other).getVariation())) {
                    return true;
                } else if (Objects.nonNull(this.variation) && Objects.nonNull(((CartItem) other).getVariation())) {
                    return Objects.equals(this.variation.getId(), ((CartItem) other).getVariation().getId());
                } else {
                    return false;
                }
            }

            return false;
        }

        return super.equals(other);
    }
}
