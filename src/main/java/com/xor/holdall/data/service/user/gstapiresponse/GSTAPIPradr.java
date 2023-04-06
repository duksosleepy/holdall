package com.xor.holdall.data.service.user.gstapiresponse;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class GSTAPIPradr {
    private GSTAPIAddress addr;

    @JsonProperty("addr")
    public GSTAPIAddress getAddr() {
        return addr;
    }

    @JsonProperty("addr")
    public void setAddr(GSTAPIAddress value) {
        this.addr = value;
    }
}
