package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONCommune {
    private String idDistrict;
    private String idCommune;
    private String name;

    @JsonProperty("districtCode")
    public String getIDDistrict() {
        return idDistrict;
    }

    @JsonProperty("districtCode")
    public void setIDDistrict(String value) {
        this.idDistrict = value;
    }

    @JsonProperty("communeCode")
    public String getIDCommune() {
        return idCommune;
    }

    @JsonProperty("communeCode")
    public void setIDCommune(String value) {
        this.idCommune = value;
    }

    @JsonProperty("communeName")
    public String getName() {
        return name;
    }

    @JsonProperty("communeName")
    public void setName(String value) {
        this.name = value;
    }
}
