package com.xor.holdall.restdataoperations.fundiin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundiinPaymentRequest {
    private String merchantID;
    private String requestType;
    private String terminalType;
    private String ipnURL;
    private String successRedirectURL;
    private String unSuccessRedirectURL;
    private String description;
    private String referenceID;
    private String extraData;
    private String paymentMethod = "WEB";
    private FundiinAmount amount;
    private List<FundiinPaymentRequestItem> items;
    private FundiinCustomer customer;

    @JsonProperty("merchantId")
    public String getMerchantID() {
        return merchantID;
    }

    @JsonProperty("merchantId")
    public void setMerchantID(String value) {
        this.merchantID = value;
    }

    @JsonProperty("requestType")
    public String getRequestType() {
        return requestType;
    }

    @JsonProperty("requestType")
    public void setRequestType(String value) {
        this.requestType = value;
    }

    @JsonProperty("terminalType")
    public String getTerminalType() {
        return terminalType;
    }

    @JsonProperty("terminalType")
    public void setTerminalType(String value) {
        this.terminalType = value;
    }

    @JsonProperty("ipnUrl")
    public String getIpnURL() {
        return ipnURL;
    }

    @JsonProperty("ipnUrl")
    public void setIpnURL(String value) {
        this.ipnURL = value;
    }

    @JsonProperty("successRedirectUrl")
    public String getSuccessRedirectURL() {
        return successRedirectURL;
    }

    @JsonProperty("successRedirectUrl")
    public void setSuccessRedirectURL(String value) {
        this.successRedirectURL = value;
    }

    @JsonProperty("unSuccessRedirectUrl")
    public String getUnSuccessRedirectURL() {
        return unSuccessRedirectURL;
    }

    @JsonProperty("unSuccessRedirectUrl")
    public void setUnSuccessRedirectURL(String value) {
        this.unSuccessRedirectURL = value;
    }

    @JsonProperty("description")
    public String getDescription() {
        return description;
    }

    @JsonProperty("description")
    public void setDescription(String value) {
        this.description = value;
    }

    @JsonProperty("referenceId")
    public String getReferenceID() {
        return referenceID;
    }

    @JsonProperty("referenceId")
    public void setReferenceID(String value) {
        this.referenceID = value;
    }

    @JsonProperty("extraData")
    public String getExtraData() {
        return extraData;
    }

    @JsonProperty("extraData")
    public void setExtraData(String value) {
        this.extraData = value;
    }

    @JsonProperty("paymentMethod")
    public String getPaymentMethod() {
        return paymentMethod;
    }

    @JsonProperty("paymentMethod")
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    @JsonProperty("amount")
    public FundiinAmount getAmount() {
        return amount;
    }

    @JsonProperty("amount")
    public void setAmount(FundiinAmount value) {
        this.amount = value;
    }

    @JsonProperty("items")
    public List<FundiinPaymentRequestItem> getItems() {
        return items;
    }

    @JsonProperty("items")
    public void setItems(List<FundiinPaymentRequestItem> value) {
        this.items = value;
    }

    @JsonProperty("customer")
    public FundiinCustomer getCustomer() {
        return customer;
    }

    @JsonProperty("customer")
    public void setCustomer(FundiinCustomer value) {
        this.customer = value;
    }
}

