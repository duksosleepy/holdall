package com.xor.holdall.restdataoperations.mjml.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MJMLResponse {
    private String html;
    private String mjml;
    private String mjmlVersion;
    private String message;

    @JsonProperty("html")
    public String getHTML() {
        return html;
    }

    @JsonProperty("html")
    public void setHTML(String value) {
        this.html = value;
    }

    @JsonProperty("mjml")
    public String getMjml() {
        return mjml;
    }

    @JsonProperty("mjml")
    public void setMjml(String value) {
        this.mjml = value;
    }

    @JsonProperty("mjml_version")
    public String getMjmlVersion() {
        return mjmlVersion;
    }

    @JsonProperty("mjml_version")
    public void setMjmlVersion(String value) {
        this.mjmlVersion = value;
    }

    @JsonProperty("message")
    public String getMessage() {
        return message;
    }

    @JsonProperty("message")
    public void setMessage(String value) {
        this.message = value;
    }
}
