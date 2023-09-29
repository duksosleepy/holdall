package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

public class JSONProvince {
    private String idProvince;
    private String name;

    @JsonProperty("provinceCode")
    public String getIDProvince() {
        return idProvince;
    }

    @JsonProperty("provinceCode")
    public void setIDProvince(String value) {
        this.idProvince = value;
    }

    @JsonProperty("provinceName")
    public String getName() {
        return name;
    }

    @JsonProperty("provinceName")
    public void setName(String value) {
        this.name = value;
    }
}
