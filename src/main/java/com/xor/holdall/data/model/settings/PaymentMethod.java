package com.xor.holdall.data.model.settings;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;

import javax.annotation.Nonnull;
import javax.persistence.Column;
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

    @Nonnull
    private String paymentMethodVN = "";

    private boolean isCash = false;
    private boolean isCashOnDelivery = false;
    private boolean showOnCheckout = false;
    private boolean bankTransfer = false;
    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String bankTransferDetails = "";

    @Nonnull
    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(@Nonnull String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @Nonnull
    public String getPaymentMethodVN() {
        return paymentMethodVN;
    }

    public void setPaymentMethodVN(@Nonnull String paymentMethodVN) {
        this.paymentMethodVN = paymentMethodVN;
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

    public boolean isShowOnCheckout() {
        return showOnCheckout;
    }

    public void setShowOnCheckout(boolean showOnCheckout) {
        this.showOnCheckout = showOnCheckout;
    }

    public void setCashOnDelivery(boolean cashOnDelivery) {
        isCashOnDelivery = cashOnDelivery;
    }

    public boolean isBankTransfer() {
        return bankTransfer;
    }

    public void setBankTransfer(boolean bankTransfer) {
        this.bankTransfer = bankTransfer;
    }

    @Nonnull
    public String getBankTransferDetails() {
        return bankTransferDetails;
    }

    public void setBankTransferDetails(@Nonnull String bankTransferDetails) {
        this.bankTransferDetails = bankTransferDetails;
    }
}
