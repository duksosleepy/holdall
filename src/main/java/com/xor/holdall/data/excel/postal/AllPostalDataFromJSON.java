package com.xor.holdall.data.excel.postal;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class AllPostalDataFromJSON {
    private List<JSONProvince> province;
    private List<JSONDistrict> district;
    private List<JSONCommune> commune;

    @JsonProperty("province")
    public List<JSONProvince> getProvince() {
        return province;
    }

    @JsonProperty("province")
    public void setProvince(List<JSONProvince> value) {
        this.province = value;
    }

    @JsonProperty("district")
    public List<JSONDistrict> getDistrict() {
        return district;
    }

    @JsonProperty("district")
    public void setDistrict(List<JSONDistrict> value) {
        this.district = value;
    }

    @JsonProperty("commune")
    public List<JSONCommune> getCommune() {
        return commune;
    }

    @JsonProperty("commune")
    public void setCommune(List<JSONCommune> value) {
        this.commune = value;
    }
}