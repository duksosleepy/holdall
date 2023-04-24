package com.xor.holdall.data.model.homepage;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import org.springframework.data.domain.Sort;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"conditions"}, defaultSortProperties = {
        "id"}, defaultSortDirection = Sort.Direction.DESC)
public class CheckoutPageConditions extends AuditableEntity {

    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String checkoutCondition;

    public String getCheckoutCondition() {
        return checkoutCondition;
    }

    public void setCheckoutCondition(String condition) {
        this.checkoutCondition = condition;
    }
}
