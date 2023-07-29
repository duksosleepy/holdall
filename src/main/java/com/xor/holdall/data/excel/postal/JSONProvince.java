package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONProvince {
    private String idProvince;
    private String name;

    @JsonProperty("idProvince")
    public String getIDProvince() {
        return idProvince;
    }

    @JsonProperty("idProvince")
    public void setIDProvince(String value) {
        this.idProvince = value;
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
