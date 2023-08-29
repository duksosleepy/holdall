package com.xor.holdall.restdataoperations.vnpost.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VNPostChargesRequestData {
    private String senderProvinceCode;
    private String senderProvinceName;
    private String senderDistrictCode;
    private String senderDistrictName;
    private String senderCommuneCode;
    private String senderCommuneName;
    private String receiverProvinceCode;
    private String receiverProvinceName;
    private String receiverDistrictCode;
    private String receiverDistrictName;
    private String receiverCommuneCode;
    private String receiverCommuneName;
    private String receiverNational;
    private Object receiverCity;
    private String orgCodeAccept;
    private String receiverPostCode;
    private double weight;
    private double width;
    private double length;
    private double height;
    private String serviceCode;
    private VNPostChargesRequestAddon[] addonService;
    private VNPostChargesRequestAddon[] additionRequest;
    private String vehicle;

    @JsonProperty("senderProvinceCode")
    public String getSenderProvinceCode() {
        return senderProvinceCode;
    }

    @JsonProperty("senderProvinceCode")
    public void setSenderProvinceCode(String value) {
        this.senderProvinceCode = value;
    }

    @JsonProperty("senderProvinceName")
    public String getSenderProvinceName() {
        return senderProvinceName;
    }

    @JsonProperty("senderProvinceName")
    public void setSenderProvinceName(String value) {
        this.senderProvinceName = value;
    }

    @JsonProperty("senderDistrictCode")
    public String getSenderDistrictCode() {
        return senderDistrictCode;
    }

    @JsonProperty("senderDistrictCode")
    public void setSenderDistrictCode(String value) {
        this.senderDistrictCode = value;
    }

    @JsonProperty("senderDistrictName")
    public String getSenderDistrictName() {
        return senderDistrictName;
    }

    @JsonProperty("senderDistrictName")
    public void setSenderDistrictName(String value) {
        this.senderDistrictName = value;
    }

    @JsonProperty("senderCommuneCode")
    public String getSenderCommuneCode() {
        return senderCommuneCode;
    }

    @JsonProperty("senderCommuneCode")
    public void setSenderCommuneCode(String value) {
        this.senderCommuneCode = value;
    }

    @JsonProperty("senderCommuneName")
    public String getSenderCommuneName() {
        return senderCommuneName;
    }

    @JsonProperty("senderCommuneName")
    public void setSenderCommuneName(String value) {
        this.senderCommuneName = value;
    }

    @JsonProperty("receiverProvinceCode")
    public String getReceiverProvinceCode() {
        return receiverProvinceCode;
    }

    @JsonProperty("receiverProvinceCode")
    public void setReceiverProvinceCode(String value) {
        this.receiverProvinceCode = value;
    }

    @JsonProperty("receiverProvinceName")
    public String getReceiverProvinceName() {
        return receiverProvinceName;
    }

    @JsonProperty("receiverProvinceName")
    public void setReceiverProvinceName(String value) {
        this.receiverProvinceName = value;
    }

    @JsonProperty("receiverDistrictCode")
    public String getReceiverDistrictCode() {
        return receiverDistrictCode;
    }

    @JsonProperty("receiverDistrictCode")
    public void setReceiverDistrictCode(String value) {
        this.receiverDistrictCode = value;
    }

    @JsonProperty("receiverDistrictName")
    public String getReceiverDistrictName() {
        return receiverDistrictName;
    }

    @JsonProperty("receiverDistrictName")
    public void setReceiverDistrictName(String value) {
        this.receiverDistrictName = value;
    }

    @JsonProperty("receiverCommuneCode")
    public String getReceiverCommuneCode() {
        return receiverCommuneCode;
    }

    @JsonProperty("receiverCommuneCode")
    public void setReceiverCommuneCode(String value) {
        this.receiverCommuneCode = value;
    }

    @JsonProperty("receiverCommuneName")
    public String getReceiverCommuneName() {
        return receiverCommuneName;
    }

    @JsonProperty("receiverCommuneName")
    public void setReceiverCommuneName(String value) {
        this.receiverCommuneName = value;
    }

    @JsonProperty("receiverNational")
    public String getReceiverNational() {
        return receiverNational;
    }

    @JsonProperty("receiverNational")
    public void setReceiverNational(String value) {
        this.receiverNational = value;
    }

    @JsonProperty("receiverCity")
    public Object getReceiverCity() {
        return receiverCity;
    }

    @JsonProperty("receiverCity")
    public void setReceiverCity(Object value) {
        this.receiverCity = value;
    }

    @JsonProperty("orgCodeAccept")
    public String getOrgCodeAccept() {
        return orgCodeAccept;
    }

    @JsonProperty("orgCodeAccept")
    public void setOrgCodeAccept(String value) {
        this.orgCodeAccept = value;
    }

    @JsonProperty("receiverPostCode")
    public String getReceiverPostCode() {
        return receiverPostCode;
    }

    @JsonProperty("receiverPostCode")
    public void setReceiverPostCode(String value) {
        this.receiverPostCode = value;
    }

    @JsonProperty("weight")
    public double getWeight() {
        return weight;
    }

    @JsonProperty("weight")
    public void setWeight(double value) {
        this.weight = value;
    }

    @JsonProperty("width")
    public double getWidth() {
        return width;
    }

    @JsonProperty("width")
    public void setWidth(double value) {
        this.width = value;
    }

    @JsonProperty("length")
    public double getLength() {
        return length;
    }

    @JsonProperty("length")
    public void setLength(double value) {
        this.length = value;
    }

    @JsonProperty("height")
    public double getHeight() {
        return height;
    }

    @JsonProperty("height")
    public void setHeight(double value) {
        this.height = value;
    }

    @JsonProperty("serviceCode")
    public String getServiceCode() {
        return serviceCode;
    }

    @JsonProperty("serviceCode")
    public void setServiceCode(String value) {
        this.serviceCode = value;
    }

    @JsonProperty("addonService")
    public VNPostChargesRequestAddon[] getAddonService() {
        return addonService;
    }

    @JsonProperty("addonService")
    public void setAddonService(VNPostChargesRequestAddon[] value) {
        this.addonService = value;
    }

    @JsonProperty("additionRequest")
    public VNPostChargesRequestAddon[] getAdditionRequest() {
        return additionRequest;
    }

    @JsonProperty("additionRequest")
    public void setAdditionRequest(VNPostChargesRequestAddon[] value) {
        this.additionRequest = value;
    }

    @JsonProperty("vehicle")
    public String getVehicle() {
        return vehicle;
    }

    @JsonProperty("vehicle")
    public void setVehicle(String value) {
        this.vehicle = value;
    }
}
