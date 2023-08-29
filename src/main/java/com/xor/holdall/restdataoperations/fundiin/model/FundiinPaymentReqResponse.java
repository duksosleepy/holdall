package com.xor.holdall.restdataoperations.fundiin.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundiinPaymentReqResponse {
    private String merchantID;
    private String referenceID;
    private String resultMsg;
    private String resultStatus;
    private String paymentURL;
    private String qrData;

    @JsonProperty("merchantId")
    public String getMerchantID() {
        return merchantID;
    }

    @JsonProperty("merchantId")
    public void setMerchantID(String value) {
        this.merchantID = value;
    }

    @JsonProperty("referenceId")
    public String getReferenceID() {
        return referenceID;
    }

    @JsonProperty("referenceId")
    public void setReferenceID(String value) {
        this.referenceID = value;
    }

    @JsonProperty("resultMsg")
    public String getResultMsg() {
        return resultMsg;
    }

    @JsonProperty("resultMsg")
    public void setResultMsg(String value) {
        this.resultMsg = value;
    }

    @JsonProperty("resultStatus")
    public String getResultStatus() {
        return resultStatus;
    }

    @JsonProperty("resultStatus")
    public void setResultStatus(String value) {
        this.resultStatus = value;
    }

    @JsonProperty("paymentUrl")
    public String getPaymentURL() {
        return paymentURL;
    }

    @JsonProperty("paymentUrl")
    public void setPaymentURL(String value) {
        this.paymentURL = value;
    }

    @JsonProperty("qrData")
    public String getQrData() {
        return qrData;
    }

    @JsonProperty("qrData")
    public void setQrData(String value) {
        this.qrData = value;
    }
}
