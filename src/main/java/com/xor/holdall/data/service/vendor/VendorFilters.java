package com.xor.holdall.data.service.vendor;

import com.xor.holdall.data.model.product.Product;

public class VendorFilters {

    private String filter;

    private Product product;

    public String getFilter() {
        return filter;
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
