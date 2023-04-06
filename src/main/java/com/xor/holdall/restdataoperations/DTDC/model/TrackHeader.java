package com.xor.holdall.restdataoperations.DTDC.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TrackHeader {
    private String strBookedDate;
    private String strBookedTime;
    private String strDestination;
    private String strStatus;
    private String strStatusTransOn;
    private String strStatusTransTime;
    private String strRemarks;
    private String strNoOfAttempts;
    private String strExpectedDeliveryDate;
    private String strExpectedAgent;
    private String strActualAgent;

    @JsonProperty("strBookedDate")
    public String getStrBookedDate() {
        return strBookedDate;
    }

    @JsonProperty("strBookedDate")
    public void setStrBookedDate(String value) {
        this.strBookedDate = value;
    }

    @JsonProperty("strBookedTime")
    public String getStrBookedTime() {
        return strBookedTime;
    }

    @JsonProperty("strBookedTime")
    public void setStrBookedTime(String value) {
        this.strBookedTime = value;
    }

    @JsonProperty("strDestination")
    public String getStrDestination() {
        return strDestination;
    }

    @JsonProperty("strDestination")
    public void setStrDestination(String value) {
        this.strDestination = value;
    }

    @JsonProperty("strStatus")
    public String getStrStatus() {
        return strStatus;
    }

    @JsonProperty("strStatus")
    public void setStrStatus(String value) {
        this.strStatus = value;
    }

    @JsonProperty("strStatusTransOn")
    public String getStrStatusTransOn() {
        return strStatusTransOn;
    }

    @JsonProperty("strStatusTransOn")
    public void setStrStatusTransOn(String value) {
        this.strStatusTransOn = value;
    }

    @JsonProperty("strStatusTransTime")
    public String getStrStatusTransTime() {
        return strStatusTransTime;
    }

    @JsonProperty("strStatusTransTime")
    public void setStrStatusTransTime(String value) {
        this.strStatusTransTime = value;
    }

    @JsonProperty("strRemarks")
    public String getStrRemarks() {
        return strRemarks;
    }

    @JsonProperty("strRemarks")
    public void setStrRemarks(String value) {
        this.strRemarks = value;
    }

    @JsonProperty("strNoOfAttempts")
    public String getStrNoOfAttempts() {
        return strNoOfAttempts;
    }

    @JsonProperty("strNoOfAttempts")
    public void setStrNoOfAttempts(String value) {
        this.strNoOfAttempts = value;
    }

    @JsonProperty("strExpectedDeliveryDate")
    public String getStrExpectedDeliveryDate() {
        return this.strExpectedDeliveryDate;
    }

    @JsonProperty("strExpectedDeliveryDate")
    public void setStrExpectedDeliveryDate(String strExpectedDeliveryDate) {
        this.strExpectedDeliveryDate = strExpectedDeliveryDate;
    }

    @JsonProperty("strExpectedAgent")
    public String getStrExpectedAgent() {
        return this.strExpectedAgent;
    }

    @JsonProperty("strExpectedAgent")
    public void setStrExpectedAgent(String strExpectedAgent) {
        this.strExpectedAgent = strExpectedAgent;
    }

    @JsonProperty("strActualAgent")
    public String getStrActualAgent() {
        return this.strActualAgent;
    }

    @JsonProperty("strActualAgent")
    public void setStrActualAgent(String strActualAgent) {
        this.strActualAgent = strActualAgent;
    }
}
