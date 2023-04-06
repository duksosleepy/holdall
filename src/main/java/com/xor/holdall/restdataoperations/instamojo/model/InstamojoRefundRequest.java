package com.xor.holdall.restdataoperations.instamojo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstamojoRefundRequest {
    private String transactionID;
    private String type;
    private String body;
    private double refundAmount;

    @JsonProperty("transaction_id")
    public String getTransactionID() {
        return transactionID;
    }

    @JsonProperty("transaction_id")
    public void setTransactionID(String value) {
        this.transactionID = value;
    }

    @JsonProperty("type")
    public String getType() {
        return type;
    }

    @JsonProperty("type")
    public void setType(String value) {
        this.type = value;
    }

    @JsonProperty("body")
    public String getBody() {
        return body;
    }

    @JsonProperty("body")
    public void setBody(String value) {
        this.body = value;
    }

    @JsonProperty("refund_amount")
    public double getRefundAmount() {
        return refundAmount;
    }

    @JsonProperty("refund_amount")
    public void setRefundAmount(double value) {
        this.refundAmount = value;
    }
}
