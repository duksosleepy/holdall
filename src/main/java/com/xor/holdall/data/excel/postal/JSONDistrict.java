package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONDistrict {
    private String idProvince;
    private String idDistrict;
    private String name;

    @JsonProperty("provinceCode")
    public String getIDProvince() {
        return idProvince;
    }

    @JsonProperty("provinceCode")
    public void setIDProvince(String value) {
        this.idProvince = value;
    }

    @JsonProperty("districtCode")
    public String getIDDistrict() {
        return idDistrict;
    }

    @JsonProperty("districtCode")
    public void setIDDistrict(String value) {
        this.idDistrict = value;
    }

    @JsonProperty("districtName")
    public String getName() {
        return name;
    }

    @JsonProperty("districtName")
    public void setName(String value) {
        this.name = value;
    }
}