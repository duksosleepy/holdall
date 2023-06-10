package com.xor.holdall.data.model.settings;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;

import javax.annotation.Nonnull;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "paymentMethod" }, defaultSortProperties = {
        "uiOrder" })
public class PaymentMethod extends UIOrdredAuditableEntity {
    @Nonnull
    @NotBlank
    private String paymentMethod = "";

    private boolean isCash = false;
    private boolean isCashOnDelivery = false;

    @Nonnull
    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(@Nonnull String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public boolean isCash() {
        return isCash;
    }

    public void setCash(boolean cash) {
        isCash = cash;
    }

    public boolean isCashOnDelivery() {
        return isCashOnDelivery;
    }

    public void setCashOnDelivery(boolean cashOnDelivery) {
        isCashOnDelivery = cashOnDelivery;
    }
}
