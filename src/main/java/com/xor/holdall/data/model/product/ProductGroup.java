package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.purchase.Vendor;
import dev.hilla.Nonnull;
import org.hibernate.annotations.SortNatural;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.*;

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

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String fullTextIndex = "";

    @Nonnull
    @NotNull
    private Double minPrice;

    @Nonnull
    @NotNull
    private Double maxPrice;

    @JsonIgnore
    @ManyToMany
    private Set<ProductGroup> relatedProducts;

    @Nullable
    @ElementCollection
    private List<ProductQuestion> productFAQ;

    @Nonnull
    @ManyToMany
    @JoinTable(name = "product_vendor_mapping")
    private Set<Vendor> canPurchaseFrom = new HashSet<>();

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

    public String getFullTextIndex() {
        return fullTextIndex;
    }

    public void setFullTextIndex(String fullTextIndex) {
        this.fullTextIndex = fullTextIndex;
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

    public Set<ProductGroup> getRelatedProducts() {
        return relatedProducts;
    }

    public void setRelatedProducts(Set<ProductGroup> relatedProducts) {
        this.relatedProducts = relatedProducts;
    }

    public List<ProductQuestion> getProductFAQ() {
        return productFAQ;
    }

    public void setProductFAQ(List<ProductQuestion> productFAQ) {
        this.productFAQ = productFAQ;
    }

    public Set<Vendor> getCanPurchaseFrom() {
        return canPurchaseFrom;
    }

    public void setCanPurchaseFrom(Set<Vendor> canPurchaseFrom) {
        this.canPurchaseFrom = canPurchaseFrom;
    }
}