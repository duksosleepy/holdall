package com.xor.holdall.data.model.product.masters;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.media.AppMedia;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.util.Objects;
import java.util.SortedSet;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"category"}, defaultSortProperties = {
        "uiOrder"})
public class ProductCategory extends UIOrdredAuditableEntity {

    @Nonnull
    @NotBlank
    @JsonView(JsonDataView.Public.class)
    private String category;

    @Nonnull
    @JsonView(JsonDataView.Public.class)
    @Column(columnDefinition = "text default ''")
    private String categoryVN;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "cat_img_id")
    private AppMedia catImage;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "cat_icon_id")
    private AppMedia catIcon;

    @JsonIgnore
    @Nullable
    @OneToOne
    @JoinColumn(name = "parent_category_id")
    private ProductCategory parentCategory;

    @Transient
    @JsonProperty("subCategories")
    private SortedSet<ProductCategory> subCategories;

    private boolean featured = false;

    private boolean forMen = false;

    private boolean forWomen = false;

    private boolean showInMenu = false;

    private boolean showInFilters = false;

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    @Nonnull
    public String getCategoryVN() {
        return categoryVN;
    }

    public void setCategoryVN(@Nonnull String categoryVN) {
        this.categoryVN = categoryVN;
    }

    @Nullable
    public AppMedia getCatImage() {
        return catImage;
    }

    public void setCatImage(@Nullable AppMedia catImage) {
        this.catImage = catImage;
    }

    public ProductCategory getParentCategory() {
        return this.parentCategory;
    }

    public void setParentCategory(ProductCategory parentCategory) {
        this.parentCategory = parentCategory;
    }

    public boolean isFeatured() {
        return this.featured;
    }

    public boolean getFeatured() {
        return this.featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    @Nullable
    public AppMedia getCatIcon() {
        return catIcon;
    }

    public void setCatIcon(@Nullable AppMedia catIcon) {
        this.catIcon = catIcon;
    }

    public boolean isForMen() {
        return forMen;
    }

    public void setForMen(boolean forMen) {
        this.forMen = forMen;
    }

    public boolean isForWomen() {
        return forWomen;
    }

    public void setForWomen(boolean forWomen) {
        this.forWomen = forWomen;
    }

    public boolean isShowInMenu() {
        return this.showInMenu;
    }

    public boolean getShowInMenu() {
        return this.showInMenu;
    }

    public void setShowInMenu(boolean showInMenu) {
        this.showInMenu = showInMenu;
    }

    public SortedSet<ProductCategory> getSubCategories() {
        return this.subCategories;
    }

    public void setSubCategories(SortedSet<ProductCategory> subCategories) {
        this.subCategories = subCategories;
    }

    public boolean isShowInFilters() {
        return showInFilters;
    }

    public void setShowInFilters(boolean showInFilters) {
        this.showInFilters = showInFilters;
    }

    @Override
    public String toString() {
        return this.getCategory()
                + (Objects.nonNull(this.getParentCategory()) ? (" - " + this.getParentCategory()) : "");
    }

}