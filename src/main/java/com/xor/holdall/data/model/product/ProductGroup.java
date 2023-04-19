package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.annotations.SortNatural;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import java.util.SortedSet;
import java.util.TreeSet;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "sku"}, defaultSortProperties = {
        "lastModifiedDate"}, defaultSortDirection = Direction.DESC)
public class ProductGroup extends Product {

    @Nullable
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "product_group_id")
    @SortNatural
    private SortedSet<ProductGroupAttributeInformation> selectedAttributes = new TreeSet<>();

    @JsonManagedReference("variation_product")
    @Nonnull
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "product_group_id", nullable = true)
    @SortNatural
    private SortedSet<@Nonnull ProductVariation> variations = new TreeSet<>();

    @Transient
    private String hasVariations = "";

    public SortedSet<ProductVariation> getVariations() {
        return this.variations;
    }

    public void setVariations(SortedSet<ProductVariation> variations) {
        this.variations = variations;
    }

    @Nullable
    public SortedSet<ProductGroupAttributeInformation> getSelectedAttributes() {
        return selectedAttributes;
    }

    public void setSelectedAttributes(@Nullable SortedSet<ProductGroupAttributeInformation> selectedAttributes) {
        this.selectedAttributes = selectedAttributes;
    }

    public String getHasVariations() {
        return CollectionUtils.isNotEmpty(getVariations()) ? "yes" : "";
    }

    public void setHasVariations(String hasVariations) {
        this.hasVariations = hasVariations;
    }
}