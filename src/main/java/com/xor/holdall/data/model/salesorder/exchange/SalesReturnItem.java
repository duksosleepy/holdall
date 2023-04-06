package com.xor.holdall.data.model.salesorder.exchange;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class SalesReturnItem extends AbstractEntity implements HasRestConnectionExternalData {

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

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "sales_return_item_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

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

    public SalesOrderItem getSoItem() {
        return this.soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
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
