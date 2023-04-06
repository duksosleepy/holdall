package com.xor.holdall.restdataoperations.DTDC.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrackDetail {
    private String strCode;
    private String strAction;
    private String strManifestNo;
    private String strOrigin;
    private String strDestination;
    private String strActionDate;
    private String strActionTime;
    private String sTrRemarks;

    @JsonProperty("strCode")
    public String getStrCode() {
        return strCode;
    }

    @JsonProperty("strCode")
    public void setStrCode(String value) {
        this.strCode = value;
    }

    @JsonProperty("strAction")
    public String getStrAction() {
        return strAction;
    }

    @JsonProperty("strAction")
    public void setStrAction(String value) {
        this.strAction = value;
    }

    @JsonProperty("strManifestNo")
    public String getStrManifestNo() {
        return strManifestNo;
    }

    @JsonProperty("strManifestNo")
    public void setStrManifestNo(String value) {
        this.strManifestNo = value;
    }

    @JsonProperty("strOrigin")
    public String getStrOrigin() {
        return strOrigin;
    }

    @JsonProperty("strOrigin")
    public void setStrOrigin(String value) {
        this.strOrigin = value;
    }

    @JsonProperty("strDestination")
    public String getStrDestination() {
        return strDestination;
    }

    @JsonProperty("strDestination")
    public void setStrDestination(String value) {
        this.strDestination = value;
    }

    @JsonProperty("strActionDate")
    public String getStrActionDate() {
        return strActionDate;
    }

    @JsonProperty("strActionDate")
    public void setStrActionDate(String value) {
        this.strActionDate = value;
    }

    @JsonProperty("strActionTime")
    public String getStrActionTime() {
        return strActionTime;
    }

    @JsonProperty("strActionTime")
    public void setStrActionTime(String value) {
        this.strActionTime = value;
    }

    @JsonProperty("sTrRemarks")
    public String getSTrRemarks() {
        return sTrRemarks;
    }

    @JsonProperty("sTrRemarks")
    public void setSTrRemarks(String value) {
        this.sTrRemarks = value;
    }
}