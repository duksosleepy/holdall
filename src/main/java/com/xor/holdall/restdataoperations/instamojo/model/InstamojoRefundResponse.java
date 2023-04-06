package com.xor.holdall.restdataoperations.instamojo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstamojoRefundResponse {
    private InstamojoRefund refund;
    private boolean success;

    @JsonProperty("refund")
    public InstamojoRefund getRefund() {
        return refund;
    }

    @JsonProperty("refund")
    public void setRefund(InstamojoRefund value) {
        this.refund = value;
    }

    @JsonProperty("success")
    public boolean getSuccess() {
        return success;
    }

    @JsonProperty("success")
    public void setSuccess(boolean value) {
        this.success = value;
    }
}
