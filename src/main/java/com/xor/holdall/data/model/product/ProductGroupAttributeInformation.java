package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"},
        defaultSortProperties = {"creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class ProductGroupAttributeInformation extends AbstractEntity implements Comparable<ProductGroupAttributeInformation> {
    @ManyToOne
    @JoinColumn(name = "attribute_id")
    private ProductAttribute attribute;

    @ManyToMany
    @JoinTable(name = "product_group_attr_info_selected_attr_items",
            joinColumns = {@JoinColumn(name = "product_group_attr_info_id")},
            inverseJoinColumns = {@JoinColumn(name = "attr_item_id")})
    @OrderBy("uiOrder")
    private Set<ProductAttributeItem> selectedAttributeItems = new HashSet<>();


    @Transient
    @JsonProperty("tempId")
    private String tempId;

    public ProductAttribute getAttribute() {
        return attribute;
    }

    public void setAttribute(ProductAttribute attribute) {
        this.attribute = attribute;
    }

    public Set<ProductAttributeItem> getSelectedAttributeItems() {
        return selectedAttributeItems;
    }

    public void setSelectedAttributeItems(Set<ProductAttributeItem> selectedAttributeItems) {
        this.selectedAttributeItems = selectedAttributeItems;
    }

    public String getTempId() {
        return tempId;
    }

    public void setTempId(String tempId) {
        this.tempId = tempId;
    }

    @Override
    public int compareTo(@Nonnull ProductGroupAttributeInformation o) {
        if (Objects.nonNull(this.getAttribute())) {
            if (Objects.isNull(o.getAttribute())) {
                return 1;
            }

            return StringUtils.compare(this.getAttribute().getName(), o.getAttribute().getName());
        } else {
            return -1;
        }
    }
}