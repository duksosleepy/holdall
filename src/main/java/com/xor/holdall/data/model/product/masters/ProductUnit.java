package com.xor.holdall.data.model.product.masters;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;

import javax.annotation.Nonnull;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "unit" }, defaultSortProperties = {
        "uiOrder" })
public class ProductUnit extends UIOrdredAuditableEntity {

    @Nonnull
    @NotBlank
    private String unit = "";

    public String getUnit() {
        return this.unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

}
