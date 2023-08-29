package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostWard {
    private String districtCode;
    private String communeName;
    private String communeCode;

    @JsonProperty("districtCode")
    public String getDistrictCode() {
        return districtCode;
    }

    @JsonProperty("districtCode")
    public void setDistrictCode(String value) {
        this.districtCode = value;
    }

    @JsonProperty("communeName")
    public String getCommuneName() {
        return communeName;
    }

    @JsonProperty("communeName")
    public void setCommuneName(String value) {
        this.communeName = value;
    }

    @JsonProperty("communeCode")
    public String getCommuneCode() {
        return communeCode;
    }

    @JsonProperty("communeCode")
    public void setCommuneCode(String value) {
        this.communeCode = value;
    }

}
