package com.xor.holdall.data.model.product.attribute;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;


import javax.annotation.Nonnull;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"}, defaultSortProperties = {
        "uiOrder"})
public class ProductAttribute extends AuditableEntity {

    @Nonnull
    @NotBlank
    private String name;

    @Nonnull
    @NotBlank
    private String nameVN;

    @JsonManagedReference(value = "attribute_items")
    @OneToMany
    @JoinColumn(name = "attribute_id")
    private Set<ProductAttributeItem> items = new HashSet<>();

    @Nonnull
    @NotNull(message = "Please enter ui order")
    @Min(value = 0, message = "Please enter valid code")
    private Integer uiOrder = Integer.MAX_VALUE;

    private boolean showOnUI = false;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameVN() {
        return nameVN;
    }

    public void setNameVN(String nameVN) {
        this.nameVN = nameVN;
    }

    public Set<ProductAttributeItem> getItems() {
        return this.items;
    }

    public void setItems(Set<ProductAttributeItem> items) {
        this.items = items;
    }

    public boolean isShowOnUI() {
        return showOnUI;
    }

    public void setShowOnUI(boolean showOnUI) {
        this.showOnUI = showOnUI;
    }

    @Nonnull
    public Integer getUiOrder() {
        return uiOrder;
    }

    public void setUiOrder(@Nonnull Integer uiOrder) {
        this.uiOrder = uiOrder;
    }
}