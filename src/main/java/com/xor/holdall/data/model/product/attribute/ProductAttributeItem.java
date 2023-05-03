package com.xor.holdall.data.model.product.attribute;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"}, defaultSortProperties = {
        "uiOrder"}, defaultSortDirection = Direction.ASC)
public class ProductAttributeItem extends UIOrdredAuditableEntity {

    @Nonnull
    @NotBlank
    private String name;

    @JsonBackReference(value = "attribute_items")
    @ManyToOne
    @JoinColumn(name = "attribute_id", insertable = false, updatable = false)
    private ProductAttribute attribute;

    @NotNull
    @Enumerated(EnumType.STRING)
    private ProductAttributeItemType attributeItemType;

    @NotNull
    private String typeValue = "#000000";

    private boolean doNotShowOnUi = false;

    public ProductAttributeItem() {
    }

    public ProductAttributeItem(String name, Integer uiOrder) {
        this.name = name;
        this.setUiOrder(uiOrder);
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ProductAttribute getAttribute() {
        return this.attribute;
    }

    public void setAttribute(ProductAttribute attribute) {
        this.attribute = attribute;
    }

    public ProductAttributeItemType getAttributeItemType() {
        return attributeItemType;
    }

    public void setAttributeItemType(ProductAttributeItemType attributeItemType) {
        this.attributeItemType = attributeItemType;
    }

    public String getTypeValue() {
        return typeValue;
    }

    public void setTypeValue(String typeValue) {
        this.typeValue = typeValue;
    }

    public boolean isDoNotShowOnUi() {
        return this.doNotShowOnUi;
    }

    public boolean getDoNotShowOnUi() {
        return this.doNotShowOnUi;
    }

    public void setDoNotShowOnUi(boolean doNotShowOnUi) {
        this.doNotShowOnUi = doNotShowOnUi;
    }

    @Override
    public boolean equals(Object other) {
        if (other instanceof ProductAttributeItem) {
            return StringUtils.equals(this.getName(), ((ProductAttributeItem) other).getName());
        }
        return super.equals(other);
    }
}
