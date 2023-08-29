package com.xor.holdall.data.model.settings;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.restdataoperations.fundiin.FundiinRestDataOperations;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"paymentMethod"}, defaultSortProperties = {
        "uiOrder"})
public class FundiinPaymentGateway extends PaymentMethod {
    private static final String TEST_MODE_BASE_URL = "https://gateway-sandbox.fundiin.vn/";
    private static final String BASE_URL = "https://gateway.fundiin.vn/";

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String clientId;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String secretKey;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String merchantId;

    private boolean productionActive;

    public FundiinPaymentGateway() {
        setPaymentMethod("Fundiin");
        setShowOnCheckout(true);
        setPaymentGateway(true);
        setPaymentGatewayFundiin(true);
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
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

    public FundiinRestDataOperations createClient() {
        return new FundiinRestDataOperations(getBaseUrl(), getClientId(), getMerchantId(), getSecretKey());
    }
}
