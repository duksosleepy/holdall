package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import org.apache.commons.collections4.CollectionUtils;

import javax.persistence.*;
import java.util.*;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "sku" }, defaultSortProperties = {
        "name" })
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
    private Set<ProductAttribute> attributes = new HashSet<>();

    @JsonIgnore
    @Transient
    private String parentSKU = "";

    public ProductVariation() {
    }

    public ProductVariation(ProductGroup parent, Set<ProductAttribute> attributes,
            List<ProductAttributeItem> attributeItem) {
        String name = parent.getName();
        String sku = parent.getSku();
        for (ProductAttributeItem productAttributeItem : attributeItem) {
            name += "-" + productAttributeItem.getName();
            sku += "-" + productAttributeItem.getName();
        }

        this.setName(name);
        this.attributes.addAll(attributes);
        this.attributeItems.addAll(attributeItem);

        this.setDescription(parent.getDescription());
        this.setProductUnit(parent.getProductUnit());
        this.setHsnCode(parent.getHsnCode());
        this.setProductCategory(parent.getProductCategory());
        this.setSku(sku);
        this.setParentSKU(parent.getSku());
        this.getPrice().setTaxClass(parent.getPrice().getTaxClass());
        this.attributes = parent.getProductAttributes();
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

    public Set<ProductAttribute> getAttributes() {
        return this.attributes;
    }

    public void setAttributes(Set<ProductAttribute> attributes) {
        this.attributes = attributes;
    }

    public String getParentSKU() {
        return this.parentSKU;
    }

    public void setParentSKU(String parentSKU) {
        this.parentSKU = parentSKU;
    }

    @Override
    public int compareTo(ProductVariation toCompare) {
        var orderThis = CollectionUtils.isNotEmpty(this.attributeItems) ? this.attributeItems.get(0).getUiOrder() : -1;
        var orderToCompare = CollectionUtils.isNotEmpty(toCompare.getAttributeItems())
                ? toCompare.getAttributeItems().get(0).getUiOrder()
                : -1;

        if (Objects.isNull(orderThis)) {
            return -1;
        }

        if (Objects.isNull(orderToCompare)) {
            return 1;
        }

        return orderThis - orderToCompare;
    }
}
