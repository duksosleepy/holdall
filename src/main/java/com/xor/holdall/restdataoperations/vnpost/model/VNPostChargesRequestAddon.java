package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostChargesRequestAddon {
    private String code;
    private String propValue;

    @JsonProperty("code")
    public String getCode() {
        return code;
    }

    @JsonProperty("code")
    public void setCode(String value) {
        this.code = value;
    }

    @JsonProperty("propValue")
    public String getPropValue() {
        return propValue;
    }

    @JsonProperty("propValue")
    public void setPropValue(String value) {
        this.propValue = value;
    }
}
