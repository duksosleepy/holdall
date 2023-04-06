package com.xor.holdall.data.model.product;

import com.xor.holdall.data.model.product.masters.ProductCategory;
import dev.hilla.Nonnull;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

public class ProductFilters implements Serializable {

    @Nonnull
    private Set<ProductCategory> categories = new HashSet<>();

    @Nonnull
    private boolean outOfStock = false;

    public Set<ProductCategory> getCategories() {
        return this.categories;
    }

    public void setCategories(Set<ProductCategory> categories) {
        this.categories = categories;
    }

    public boolean isOutOfStock() {
        return this.outOfStock;
    }

    public boolean getOutOfStock() {
        return this.outOfStock;
    }

    public void setOutOfStock(boolean outOfStock) {
        this.outOfStock = outOfStock;
    }
}
