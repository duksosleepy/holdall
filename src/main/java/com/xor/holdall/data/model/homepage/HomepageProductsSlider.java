package com.xor.holdall.data.model.homepage;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "sliderName" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
public class HomepageProductsSlider extends AuditableEntity {

    @Nonnull
    @NotBlank
    private String sliderName = "";

    @Nonnull
    @NotBlank
    private String sliderNameVN = "";

    @Nonnull
    @NotNull
    @NotEmpty
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "homepage_products_slider_categories", joinColumns = {
            @JoinColumn(name = "homepage_products_slider_id") }, inverseJoinColumns = {
                    @JoinColumn(name = "product_category_id") })
    private Set<ProductCategory> categoriesToShow = new HashSet<>();

    public String getSliderName() {
        return this.sliderName;
    }

    public void setSliderName(String sliderName) {
        this.sliderName = sliderName;
    }

    @Nonnull
    public String getSliderNameVN() {
        return sliderNameVN;
    }

    public void setSliderNameVN(@Nonnull String sliderNameVN) {
        this.sliderNameVN = sliderNameVN;
    }

    public Set<ProductCategory> getCategoriesToShow() {
        return this.categoriesToShow;
    }

    public void setCategoriesToShow(Set<ProductCategory> categoriesToShow) {
        this.categoriesToShow = categoriesToShow;
    }

}
