package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONDistrict {
    private String idProvince;
    private String idDistrict;
    private String name;

    @JsonProperty("idProvince")
    public String getIDProvince() {
        return idProvince;
    }

    @JsonProperty("idProvince")
    public void setIDProvince(String value) {
        this.idProvince = value;
    }

    @JsonProperty("idDistrict")
    public String getIDDistrict() {
        return idDistrict;
    }

    @JsonProperty("idDistrict")
    public void setIDDistrict(String value) {
        this.idDistrict = value;
    }

    @JsonProperty("name")
    public String getName() {
        return name;
    }

    @JsonProperty("name")
    public void setName(String value) {
        this.name = value;
    }
}