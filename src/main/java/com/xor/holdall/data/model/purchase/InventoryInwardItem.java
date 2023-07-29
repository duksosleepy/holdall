package com.xor.holdall.data.model.purchase;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import dev.hilla.Nonnull;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class InventoryInwardItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @JsonIgnore
    @ManyToOne()
    @JoinColumn(name = "inward_id", insertable = false, updatable = false)
    private InventoryInward order;

    @NotNull
    private Double price = 0d;

    @NotNull
    private Double tax = 0d;

    @Transient
    private double total;

    @Transient
    private String totalFormatted;

    @Transient
    private String priceFormatted;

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

    public InventoryInward getOrder() {
        return order;
    }

    public void setOrder(InventoryInward order) {
        this.order = order;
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

    public double getTotal() {
        var subTotal = getPrice() * getQuantity();
        var tax = subTotal * getTax() / 100;
        return subTotal + tax;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getTotalFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(getTotal()));
    }

    public void setTotalFormatted(String totalFormatted) {
        this.totalFormatted = totalFormatted;
    }

    public String getPriceFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(getPrice()));
    }

    public void setPriceFormatted(String priceFormatted) {
        this.priceFormatted = priceFormatted;
    }
}
