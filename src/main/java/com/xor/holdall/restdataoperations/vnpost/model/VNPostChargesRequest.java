package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostChargesRequest {
    private long scope = 1;
    private String customerCode;
    private VNPostChargesRequestData data;

    @JsonProperty("scope")
    public long getScope() {
        return scope;
    }

    @JsonProperty("scope")
    public void setScope(long value) {
        this.scope = value;
    }

    @JsonProperty("customerCode")
    public String getCustomerCode() {
        return customerCode;
    }

    @JsonProperty("customerCode")
    public void setCustomerCode(String value) {
        this.customerCode = value;
    }

    @JsonProperty("data")
    public VNPostChargesRequestData getData() {
        return data;
    }

    @JsonProperty("data")
    public void setData(VNPostChargesRequestData value) {
        this.data = value;
    }
}
