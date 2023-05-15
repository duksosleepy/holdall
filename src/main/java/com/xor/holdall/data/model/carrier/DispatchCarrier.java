package com.xor.holdall.data.model.carrier;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class DispatchCarrier extends AuditableEntity {

    @Nonnull
    @NotBlank(message = "Please enter carrier name")
    private String name;

    private boolean hasTracking;

    @Nullable
    private String trackingPageURL = "";

    @Nonnull
    @NotNull
    private Double defaultShippingAmount = 0d;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isHasTracking() {
        return hasTracking;
    }

    public void setHasTracking(boolean hasTracking) {
        this.hasTracking = hasTracking;
    }

    public String getTrackingPageURL() {
        return this.trackingPageURL;
    }

    public void setTrackingPageURL(String trackingPageURL) {
        this.trackingPageURL = trackingPageURL;
    }

    public Double getDefaultShippingAmount() {
        return defaultShippingAmount;
    }

    public void setDefaultShippingAmount(Double defaultShippingAmount) {
        this.defaultShippingAmount = defaultShippingAmount;
    }
}