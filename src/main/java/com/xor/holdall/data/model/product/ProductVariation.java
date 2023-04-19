package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nonnull;
import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "sku"}, defaultSortProperties = {
        "name"})
public class ProductVariation extends Product implements Comparable<ProductVariation> {

    @ManyToMany
    @JoinTable(name = "product_attribute_items")
    private List<ProductAttributeItem> attributeItems = new ArrayList<>();

    @JsonBackReference("variation_product")
    @ManyToOne
    @JoinColumn(name = "product_group_id", insertable = false, updatable = false)
    private ProductGroup parentGroup;

    @JsonIgnore
    @Transient
    private String parentSKU = "";

    public ProductVariation() {
    }

    public ProductVariation(ProductGroup parent,
                            List<ProductAttributeItem> attributeItems, Set<WarehouseOpeningStock> openingStocks) {
        StringBuilder name = new StringBuilder(parent.getName());
        StringBuilder sku = new StringBuilder(parent.getSku());
        for (ProductAttributeItem productAttributeItem : attributeItems) {
            name.append("-").append(productAttributeItem.getName());
            sku.append("-").append(productAttributeItem.getName());
        }

        this.setName(name.toString());
        this.attributeItems.addAll(attributeItems);

        this.setDescription(parent.getDescription());
        this.setProductUnit(parent.getProductUnit());
        this.setHsnCode(parent.getHsnCode());
        this.setProductCategory(parent.getProductCategory());
        this.setSku(sku.toString());
        this.setParentSKU(parent.getSku());
        this.getPrice().setTaxClass(parent.getPrice().getTaxClass());
        this.setBrand(parent.getBrand());
        this.setOpeningStock(openingStocks);
    }

    public List<ProductAttributeItem> getAttributeItems() {
        return this.attributeItems;
    }

    public void setAttributeItems(List<ProductAttributeItem> attributeItems) {
        this.attributeItems = attributeItems;
    }

    public ProductGroup getParentGroup() {
        return this.parentGroup;
    }

    public void setParentGroup(ProductGroup parentGroup) {
        this.parentGroup = parentGroup;
    }

    public String getParentSKU() {
        return this.parentSKU;
    }

    public void setParentSKU(String parentSKU) {
        this.parentSKU = parentSKU;
    }

    @Override
    public int compareTo(@Nonnull ProductVariation toCompare) {
        if (StringUtils.isBlank(toCompare.getSku())) {
            return 1;
        }

        if (StringUtils.isBlank(this.getSku())) {
            return -1;
        }

        return StringUtils.compare(this.getSku(), toCompare.getSku());
    }
}