package com.xor.holdall.data.model.product.masters;

import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.media.AppMedia;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"brandName"}, defaultSortProperties = {
        "uiOrder"})
public class Brand extends UIOrdredAuditableEntity {

    @Nonnull
    @NotBlank
    @JsonView(JsonDataView.Public.class)
    private String brandName;

    @Nonnull
    @NotBlank
    @JsonView(JsonDataView.Public.class)
    private String brandNameVN;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "brand_img_id")
    private AppMedia brandImage;

    private boolean featured = false;

    private boolean showInFilters = false;

    @Nonnull
    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(@Nonnull String brandName) {
        this.brandName = brandName;
    }

    @Nonnull
    public String getBrandNameVN() {
        return brandNameVN;
    }

    public void setBrandNameVN(@Nonnull String brandNameVN) {
        this.brandNameVN = brandNameVN;
    }

    @Nullable
    public AppMedia getBrandImage() {
        return brandImage;
    }

    public void setBrandImage(@Nullable AppMedia brandImage) {
        this.brandImage = brandImage;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isShowInFilters() {
        return showInFilters;
    }

    public void setShowInFilters(boolean showInFilters) {
        this.showInFilters = showInFilters;
    }
}