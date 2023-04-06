package com.xor.holdall.data.model.salesorder.creditnote;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturnItem;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CreditNoteItem extends AbstractEntity implements HasRestConnectionExternalData {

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

    private Double price;

    private Double discount;

    private Double tax;

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;

    @Nullable
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_return_item_id", nullable = true)
    private SalesReturnItem soReturnItem;

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "credit_note_item_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public CreditNoteItem() {
    }

    public CreditNoteItem(SalesReturnItem item) {
        this.product = item.getProduct();
        this.variation = item.getVariation();
        this.quantity = item.getQuantity();
        this.price = item.getSoItem().getPrice();
        this.discount = item.getSoItem().getDiscount();
        this.tax = item.getSoItem().getTax();
        this.soItem = item.getSoItem();
        this.soReturnItem = item;
    }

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

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscount() {
        return this.discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getTax() {
        return this.tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public SalesOrderItem getSoItem() {
        return this.soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    public SalesReturnItem getSoReturnItem() {
        return this.soReturnItem;
    }

    public void setSoReturnItem(SalesReturnItem soReturnItem) {
        this.soReturnItem = soReturnItem;
    }

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

}
