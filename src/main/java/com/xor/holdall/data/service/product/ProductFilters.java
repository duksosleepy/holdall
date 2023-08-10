package com.xor.holdall.data.service.product;

import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProductFilters {
    private String nameOrSKU;

    private Double minPrice;

    private Double maxPrice;

    private Set<@Nonnull ProductCategory> categories;

    private Set<@Nonnull Brand> brands;

    private Map<Long, @Nonnull List<@Nonnull ProductAttributeItem>> attributeItems;

    private Warehouse warehouse;

    private LocalDateTime startDateForInventoryReport;
    private LocalDateTime endDateForInventoryReport;

    private String sortBy;

    private int itemsLimit;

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

    public Set<ProductCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<ProductCategory> categories) {
        this.categories = categories;
    }

    public Set<Brand> getBrands() {
        return brands;
    }

    public void setBrands(Set<Brand> brands) {
        this.brands = brands;
    }

    public Map<Long, List<ProductAttributeItem>> getAttributeItems() {
        return attributeItems;
    }

    public void setAttributeItems(Map<Long, List<ProductAttributeItem>> attributeItems) {
        this.attributeItems = attributeItems;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public LocalDateTime getStartDateForInventoryReport() {
        return startDateForInventoryReport;
    }

    public void setStartDateForInventoryReport(LocalDateTime startDateForInventoryReport) {
        this.startDateForInventoryReport = startDateForInventoryReport;
    }

    public LocalDateTime getEndDateForInventoryReport() {
        return endDateForInventoryReport;
    }

    public void setEndDateForInventoryReport(LocalDateTime endDateForInventoryReport) {
        this.endDateForInventoryReport = endDateForInventoryReport;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public int getItemsLimit() {
        return itemsLimit;
    }

    public void setItemsLimit(int itemsLimit) {
        this.itemsLimit = itemsLimit;
    }
}
