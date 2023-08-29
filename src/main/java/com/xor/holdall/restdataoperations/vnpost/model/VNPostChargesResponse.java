package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostChargesResponse {
    private String serviceCode;
    private Object serviceName;
    private long weightConvert;
    private long priceWeight;
    private long mainFee;
    private long totalFee;
    private Object addonService;
    private Object additionRequest;
    private long vasfee;

    @JsonProperty("serviceCode")
    public String getServiceCode() {
        return serviceCode;
    }

    @JsonProperty("serviceCode")
    public void setServiceCode(String value) {
        this.serviceCode = value;
    }

    @JsonProperty("serviceName")
    public Object getServiceName() {
        return serviceName;
    }

    @JsonProperty("serviceName")
    public void setServiceName(Object value) {
        this.serviceName = value;
    }

    @JsonProperty("weightConvert")
    public long getWeightConvert() {
        return weightConvert;
    }

    @JsonProperty("weightConvert")
    public void setWeightConvert(long value) {
        this.weightConvert = value;
    }

    @JsonProperty("priceWeight")
    public long getPriceWeight() {
        return priceWeight;
    }

    @JsonProperty("priceWeight")
    public void setPriceWeight(long value) {
        this.priceWeight = value;
    }

    @JsonProperty("mainFee")
    public long getMainFee() {
        return mainFee;
    }

    @JsonProperty("mainFee")
    public void setMainFee(long value) {
        this.mainFee = value;
    }

    @JsonProperty("totalFee")
    public long getTotalFee() {
        return totalFee;
    }

    @JsonProperty("totalFee")
    public void setTotalFee(long value) {
        this.totalFee = value;
    }

    @JsonProperty("addonService")
    public Object getAddonService() {
        return addonService;
    }

    @JsonProperty("addonService")
    public void setAddonService(Object value) {
        this.addonService = value;
    }

    @JsonProperty("additionRequest")
    public Object getAdditionRequest() {
        return additionRequest;
    }

    @JsonProperty("additionRequest")
    public void setAdditionRequest(Object value) {
        this.additionRequest = value;
    }

    @JsonProperty("vasfee")
    public long getVasfee() {
        return vasfee;
    }

    @JsonProperty("vasfee")
    public void setVasfee(long value) {
        this.vasfee = value;
    }
}
