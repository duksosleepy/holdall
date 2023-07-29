package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONCommune {
    private String idDistrict;
    private String idCommune;
    private String name;

    @JsonProperty("idDistrict")
    public String getIDDistrict() {
        return idDistrict;
    }

    @JsonProperty("idDistrict")
    public void setIDDistrict(String value) {
        this.idDistrict = value;
    }

    @JsonProperty("idCommune")
    public String getIDCommune() {
        return idCommune;
    }

    @JsonProperty("idCommune")
    public void setIDCommune(String value) {
        this.idCommune = value;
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
