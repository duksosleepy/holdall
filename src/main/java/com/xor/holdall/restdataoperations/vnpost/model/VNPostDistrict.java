package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostDistrict {
    private String districtCode;
    private String districtName;
    private String provinceCode;

    @JsonProperty("districtCode")
    public String getDistrictCode() {
        return districtCode;
    }

    @JsonProperty("districtCode")
    public void setDistrictCode(String value) {
        this.districtCode = value;
    }

    @JsonProperty("districtName")
    public String getDistrictName() {
        return districtName;
    }

    @JsonProperty("districtName")
    public void setDistrictName(String value) {
        this.districtName = value;
    }

    @JsonProperty("provinceCode")
    public String getProvinceCode() {
        return provinceCode;
    }

    @JsonProperty("provinceCode")
    public void setProvinceCode(String value) {
        this.provinceCode = value;
    }
}
