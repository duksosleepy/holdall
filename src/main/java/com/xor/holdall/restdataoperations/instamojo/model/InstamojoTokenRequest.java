package com.xor.holdall.restdataoperations.instamojo.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class InstamojoTokenRequest {
    private String grantType;
    private String clientID;
    private String clientSecret;

    @JsonProperty("grant_type")
    public String getGrantType() {
        return grantType;
    }

    @JsonProperty("grant_type")
    public void setGrantType(String value) {
        this.grantType = value;
    }

    @JsonProperty("client_id")
    public String getClientID() {
        return clientID;
    }

    @JsonProperty("client_id")
    public void setClientID(String value) {
        this.clientID = value;
    }

    @JsonProperty("client_secret")
    public String getClientSecret() {
        return clientSecret;
    }

    @JsonProperty("client_secret")
    public void setClientSecret(String value) {
        this.clientSecret = value;
    }
}
