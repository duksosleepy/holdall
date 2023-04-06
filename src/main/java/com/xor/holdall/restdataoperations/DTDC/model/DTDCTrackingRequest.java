package com.xor.holdall.restdataoperations.DTDC.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DTDCTrackingRequest {
    private String trkType = "cnno";
    private String strcnno;
    private String addtnlDtl = "Y";

    public DTDCTrackingRequest(String trackingNo) {
        this.strcnno = trackingNo.trim();
    }

    @JsonProperty("trkType")
    public String getTrkType() {
        return trkType;
    }

    @JsonProperty("trkType")
    public void setTrkType(String value) {
        this.trkType = value;
    }

    @JsonProperty("strcnno")
    public String getStrcnno() {
        return strcnno;
    }

    @JsonProperty("strcnno")
    public void setStrcnno(String value) {
        this.strcnno = value;
    }

    @JsonProperty("addtnlDtl")
    public String getAddtnlDtl() {
        return addtnlDtl;
    }

    @JsonProperty("addtnlDtl")
    public void setAddtnlDtl(String value) {
        this.addtnlDtl = value;
    }
}
