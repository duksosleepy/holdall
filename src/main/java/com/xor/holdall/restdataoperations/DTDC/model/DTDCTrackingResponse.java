package com.xor.holdall.restdataoperations.DTDC.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DTDCTrackingResponse {
    private long statusCode;
    private boolean statusFlag;
    private String status;
    private Object errorDetails;
    private TrackHeader trackHeader;
    private TrackDetail[] trackDetails;

    @JsonProperty("statusCode")
    public long getStatusCode() {
        return statusCode;
    }

    @JsonProperty("statusCode")
    public void setStatusCode(long value) {
        this.statusCode = value;
    }

    @JsonProperty("statusFlag")
    public boolean getStatusFlag() {
        return statusFlag;
    }

    @JsonProperty("statusFlag")
    public void setStatusFlag(boolean value) {
        this.statusFlag = value;
    }

    @JsonProperty("status")
    public String getStatus() {
        return status;
    }

    @JsonProperty("status")
    public void setStatus(String value) {
        this.status = value;
    }

    @JsonProperty("errorDetails")
    public Object getErrorDetails() {
        return errorDetails;
    }

    @JsonProperty("errorDetails")
    public void setErrorDetails(Object value) {
        this.errorDetails = value;
    }

    @JsonProperty("trackHeader")
    public TrackHeader getTrackHeader() {
        return trackHeader;
    }

    @JsonProperty("trackHeader")
    public void setTrackHeader(TrackHeader value) {
        this.trackHeader = value;
    }

    @JsonProperty("trackDetails")
    public TrackDetail[] getTrackDetails() {
        return trackDetails;
    }

    @JsonProperty("trackDetails")
    public void setTrackDetails(TrackDetail[] value) {
        this.trackDetails = value;
    }
}