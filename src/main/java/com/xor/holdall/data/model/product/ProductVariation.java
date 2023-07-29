package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;

import javax.persistence.*;
import java.util.*;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "sku"}, defaultSortProperties = {
        "name"})
public class ProductVariation extends Product implements Comparable<ProductVariation> {


    @Nonnull
    @ManyToMany
    @JoinTable(name = "product_attribute_items")
    private List<@Nonnull ProductAttributeItem> attributeItems = new ArrayList<>();

    @JsonBackReference("variation_product")
    @ManyToOne
    @JoinColumn(name = "product_group_id", insertable = false, updatable = false)
    private ProductGroup parentGroup;

    @JsonIgnore
    @Transient
    @JsonProperty("parentSKU")
    private String parentSKU = "";

    @Transient
    @JsonProperty("tempId")
    private String tempId = "";

    @Nonnull
    @Transient
    private Map<@Nonnull String, @Nonnull String> itemAttrMap = new HashMap<>();

    public ProductVariation() {
    }

    public ProductVariation(ProductGroup parent,
                            List<ProductAttributeItem> attributeItems, Set<WarehouseOpeningStock> openingStocks, String tempId) {
        StringBuilder name = new StringBuilder(parent.getName());
        StringBuilder sku = new StringBuilder(parent.getSku());
        for (ProductAttributeItem productAttributeItem : attributeItems) {
            name.append("-").append(productAttributeItem.getName());
            sku.append("-").append(productAttributeItem.getName());
        }

        this.tempId = tempId;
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

    public String getTempId() {
        return tempId;
    }

    public void setTempId(String tempId) {
        this.tempId = tempId;
    }

    public Map<@Nonnull String, @Nonnull String> getItemAttrMap() {
        Map<String, String> dataMap = new HashMap<>();
        for (ProductAttributeItem attributeItem : getAttributeItems()) {
            dataMap.put(attributeItem.getAttribute().getName(), attributeItem.getName());
        }
        return dataMap;
    }

    public void setItemAttrMap(Map<String, String> itemAttrMap) {
        this.itemAttrMap = itemAttrMap;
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