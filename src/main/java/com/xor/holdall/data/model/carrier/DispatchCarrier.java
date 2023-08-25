package com.xor.holdall.data.model.carrier;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.annotations.validation.GWNoDuplication;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Direction.DESC)
@Inheritance(strategy = InheritanceType.JOINED)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class DispatchCarrier extends AuditableEntity {

    @Nonnull
    @NotBlank(message = "Please enter carrier name")
    @GWNoDuplication(message = "Dispatch Carrier with this name already exists please enter different name")
    private String name;

    private boolean isSelfPickup = false;

    private boolean hasTracking;

    private boolean hasAPI = false;

    @Nullable
    private String trackingPageURL = "";

    @Nonnull
    @NotNull
    private Double defaultShippingAmount = 0d;

    private boolean showOnCheckout = false;

    private boolean showOnPOSInvoice = false;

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

    public boolean isHasAPI() {
        return hasAPI;
    }

    public void setHasAPI(boolean hasAPI) {
        this.hasAPI = hasAPI;
    }

    public boolean isSelfPickup() {
        return isSelfPickup;
    }

    public void setSelfPickup(boolean selfPickup) {
        isSelfPickup = selfPickup;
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

    public boolean isShowOnCheckout() {
        return showOnCheckout;
    }

    public void setShowOnCheckout(boolean showOnCheckout) {
        this.showOnCheckout = showOnCheckout;
    }

    public boolean isShowOnPOSInvoice() {
        return showOnPOSInvoice;
    }

    public void setShowOnPOSInvoice(boolean showOnPOSInvoice) {
        this.showOnPOSInvoice = showOnPOSInvoice;
    }
}