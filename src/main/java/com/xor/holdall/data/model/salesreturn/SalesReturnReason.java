package com.xor.holdall.data.model.salesreturn;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"reason"}, defaultSortProperties = {
        "reason"}, defaultSortDirection = Sort.Direction.DESC)
public class SalesReturnReason extends AbstractEntity {

    private String reason;

    private boolean damagedInventoryReason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isDamagedInventoryReason() {
        return damagedInventoryReason;
    }

    public void setDamagedInventoryReason(boolean damagedInventoryReason) {
        this.damagedInventoryReason = damagedInventoryReason;
    }
}