package com.xor.holdall.data.model.settings;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.utils.VNPayPaymentOperations;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;
import java.io.UnsupportedEncodingException;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "paymentMethod" }, defaultSortProperties = {
        "uiOrder" })
public class VNPayPaymentGateway extends PaymentMethod {
    private static final String TEST_MODE_BASE_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private static final String BASE_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String tmnCode;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String hashSecret;

    private boolean productionActive;

    public VNPayPaymentGateway() {
        setPaymentMethod("Instamojo");
        setShowOnCheckout(true);
        setPaymentGateway(true);
    }

    public String getTmnCode() {
        return tmnCode;
    }

    public void setTmnCode(String tmnCode) {
        this.tmnCode = tmnCode;
    }

    public String getHashSecret() {
        return hashSecret;
    }

    public void setHashSecret(String hashSecret) {
        this.hashSecret = hashSecret;
    }

    public boolean isProductionActive() {
        return productionActive;
    }

    public void setProductionActive(boolean productionActive) {
        this.productionActive = productionActive;
    }

    public String getBaseUrl() {
        return isProductionActive() ? BASE_URL : TEST_MODE_BASE_URL;
    }

    public String createURL(SalesOrder order, Double amount, String locale, String ipAddress) throws UnsupportedEncodingException {
        return VNPayPaymentOperations.createURLForOrder(order, amount, getBaseUrl(), getTmnCode(), getHashSecret(), locale, ipAddress);
    }
}
