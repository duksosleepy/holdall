package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.annotations.SortNatural;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "sku" }, defaultSortProperties = {
        "lastModifiedDate" }, defaultSortDirection = Direction.DESC)
public class ProductGroup extends Product {

    @Nullable
    @ManyToMany
    @JoinTable(name = "product_group_attributes")
    private Set<ProductAttribute> productAttributes = new HashSet<>();

    @JsonManagedReference("variation_product")
    @Nonnull
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "product_group_id", nullable = true)
    @SortNatural
    private SortedSet<@Nonnull ProductVariation> variations = new TreeSet<>();

    @Transient
    private Set<ProductAttributeItem> productAttributesItems = new HashSet<>();

    @Transient
    private String hasVariations = "";

    public SortedSet<ProductVariation> getVariations() {
        return this.variations;
    }

    public void setVariations(SortedSet<ProductVariation> variations) {
        this.variations = variations;
    }

    public Set<ProductAttribute> getProductAttributes() {
        return this.productAttributes;
    }

    public void setProductAttributes(Set<ProductAttribute> productAttributes) {
        this.productAttributes = productAttributes;
    }

    public String getHasVariations() {
        return CollectionUtils.isNotEmpty(getVariations()) ? "yes" : "";
    }

    public void setHasVariations(String hasVariations) {
        this.hasVariations = hasVariations;
    }

    public Set<ProductAttributeItem> getProductAttributesItems() {
        if (CollectionUtils.isNotEmpty(variations)) {
            for (ProductVariation variation : variations) {
                this.productAttributesItems.addAll(variation.getAttributeItems());
            }
        }
        return this.productAttributesItems;
    }

    public void setProductAttributesItems(Set<ProductAttributeItem> productAttributesItems) {
        this.productAttributesItems = productAttributesItems;
    }
}
