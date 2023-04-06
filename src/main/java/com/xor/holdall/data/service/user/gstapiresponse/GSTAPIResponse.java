package com.xor.holdall.data.service.user.gstapiresponse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GSTAPIResponse {
    private boolean error;
    private String message;
    private GSTAPITaxpayerInfo taxpayerInfo;

    @JsonProperty("error")
    public boolean getError() {
        return error;
    }

    @JsonProperty("error")
    public void setError(boolean value) {
        this.error = value;
    }

    @JsonProperty("message")
    public String getMessage() {
        return message;
    }

    @JsonProperty("message")
    public void setMessage(String value) {
        this.message = value;
    }

    @JsonProperty("taxpayerInfo")
    public GSTAPITaxpayerInfo getTaxpayerInfo() {
        return taxpayerInfo;
    }

    @JsonProperty("taxpayerInfo")
    public void setTaxpayerInfo(GSTAPITaxpayerInfo value) {
        this.taxpayerInfo = value;
    }
}
