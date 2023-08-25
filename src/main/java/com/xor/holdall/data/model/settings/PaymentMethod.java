package com.xor.holdall.data.model.settings;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import com.xor.holdall.data.model.media.AppMedia;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"paymentMethod"}, defaultSortProperties = {
        "uiOrder"})
@Inheritance(strategy = InheritanceType.JOINED)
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
    private boolean paymentGateway = false;
    private boolean paymentGatewayVnPay = false;
    private boolean paymentGatewayFundiin = false;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String bankTransferDetails = "";

    @Nullable
    @ManyToOne
    @JoinColumn(name = "gateway_icon_id")
    private AppMedia gatewayIcon;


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

    public void setCashOnDelivery(boolean cashOnDelivery) {
        isCashOnDelivery = cashOnDelivery;
    }

    public boolean isShowOnCheckout() {
        return showOnCheckout;
    }

    public void setShowOnCheckout(boolean showOnCheckout) {
        this.showOnCheckout = showOnCheckout;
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

    public boolean isPaymentGateway() {
        return paymentGateway;
    }

    public void setPaymentGateway(boolean paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    @Nullable
    public AppMedia getGatewayIcon() {
        return gatewayIcon;
    }

    public void setGatewayIcon(@Nullable AppMedia gatewayIcon) {
        this.gatewayIcon = gatewayIcon;
    }

    public boolean isPaymentGatewayVnPay() {
        return paymentGatewayVnPay;
    }

    public void setPaymentGatewayVnPay(boolean paymentGatewayVnPay) {
        this.paymentGatewayVnPay = paymentGatewayVnPay;
    }

    public boolean isPaymentGatewayFundiin() {
        return paymentGatewayFundiin;
    }

    public void setPaymentGatewayFundiin(boolean paymentGatewayFundiin) {
        this.paymentGatewayFundiin = paymentGatewayFundiin;
    }
}
