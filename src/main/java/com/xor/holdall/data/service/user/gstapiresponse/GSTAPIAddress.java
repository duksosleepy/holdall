package com.xor.holdall.data.service.user.gstapiresponse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.postal.PostalState;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GSTAPIAddress {
    private String area;
    private String addressLine1;
    private String addressLine2;
    private String location;
    private String state;
    private String city;
    private String pinCode;

    @JsonProperty("bnm")
    public String getArea() {
        return area;
    }

    @JsonProperty("bnm")
    public void setArea(String value) {
        this.area = value;
    }

    @JsonProperty("st")
    public String getAddressLine2() {
        return addressLine2;
    }

    @JsonProperty("st")
    public void setAddressLine2(String value) {
        this.addressLine2 = value;
    }

    @JsonProperty("loc")
    public String getLocation() {
        return location;
    }

    @JsonProperty("loc")
    public void setLocation(String value) {
        this.location = value;
    }

    @JsonProperty("bno")
    public String getAddressLine1() {
        return this.addressLine1;
    }

    @JsonProperty("bno")
    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    @JsonProperty("stcd")
    public String getState() {
        return this.state;
    }

    @JsonProperty("stcd")
    public void setState(String state) {
        this.state = state;
    }

    @JsonProperty("dst")
    public String getCity() {
        return this.city;
    }

    @JsonProperty("dst")
    public void setCity(String city) {
        this.city = city;
    }

    @JsonProperty("pncd")
    public String getPinCode() {
        return this.pinCode;
    }

    @JsonProperty("pncd")
    public void setPinCode(String pinCode) {
        this.pinCode = pinCode;
    }

    public PostalAddress convertToPostalAddress(String attention) {
        PostalAddress address = new PostalAddress();
        address.setAddressAttention(attention);
        address.setAddressLine1(getAddressLine1());
        address.setAddressLine2(getAddressLine2());
        address.setCity(getCity());
        address.setLandmark(getLocation());
        address.setPin(getPinCode());
        address.setState(PostalState.forDisplayName(getState().trim()));

        return address;
    }

}
