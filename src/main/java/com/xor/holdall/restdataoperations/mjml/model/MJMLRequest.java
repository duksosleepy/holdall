package com.xor.holdall.restdataoperations.mjml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MJMLRequest {
    private String mjml;

    public MJMLRequest() {
    }

    public MJMLRequest(String mjml) {
        this.mjml = mjml;
    }

    @JsonProperty("mjml")
    public String getMjml() {
        return mjml;
    }

    @JsonProperty("mjml")
    public void setMjml(String value) {
        this.mjml = value;
    }
}
