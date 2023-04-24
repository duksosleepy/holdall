package com.xor.holdall.data.service.product;

import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;

import java.util.List;

public class ProductFilters {
    private String nameOrSKU;

    private Double minPrice;

    private Double maxPrice;

    private List<ProductCategory> categories;

    private List<Brand> brands;

    private List<ProductAttributeItem> attributeItems;

    public String getNameOrSKU() {
        return nameOrSKU;
    }

    public void setNameOrSKU(String nameOrSKU) {
        this.nameOrSKU = nameOrSKU;
    }

    public Double getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public List<ProductCategory> getCategories() {
        return categories;
    }

    public void setCategories(List<ProductCategory> categories) {
        this.categories = categories;
    }

    public List<Brand> getBrands() {
        return brands;
    }

    public void setBrands(List<Brand> brands) {
        this.brands = brands;
    }

    public List<ProductAttributeItem> getAttributeItems() {
        return attributeItems;
    }

    public void setAttributeItems(List<ProductAttributeItem> attributeItems) {
        this.attributeItems = attributeItems;
    }
}
