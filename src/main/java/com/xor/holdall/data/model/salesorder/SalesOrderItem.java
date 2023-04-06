package com.xor.holdall.data.model.salesorder;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.postal.PostalState;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class SalesOrderItem extends AbstractEntity implements HasRestConnectionExternalData {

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

    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    private SalesOrder order;

    private Double price;

    private Double tax;

    private Double discount;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double refundedQuantity = 0d;

    @Transient
    private Double newRefundedQuantity = 0d;

    private String refundReason;

    @Transient
    @Nullable
    private PostalState billingState;

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "sales_order_item_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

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

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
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

    public PostalState getBillingState() {
        return Objects.nonNull(getOrder()) && Objects.nonNull(getOrder().getBillingAddress())
                ? getOrder().getBillingAddress().getState()
                : this.billingState;
    }

    public void setBillingState(PostalState billingState) {
        this.billingState = billingState;
    }

}
