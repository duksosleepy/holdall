package com.xor.holdall.data.model.restapiconnection;

import javax.persistence.Embeddable;
import javax.validation.constraints.NotNull;

@Embeddable
public class TranportItemDetails {
    @NotNull
    private String transportItemId = "";

    @NotNull
    private String transportItemName = "";

    @NotNull
    private String transportItemHSNOrSac = "";

    public String getTransportItemId() {
        return this.transportItemId;
    }

    public void setTransportItemId(String transportItemId) {
        this.transportItemId = transportItemId;
    }

    public String getTransportItemName() {
        return this.transportItemName;
    }

    public void setTransportItemName(String transportItemName) {
        this.transportItemName = transportItemName;
    }

    public String getTransportItemHSNOrSac() {
        return this.transportItemHSNOrSac;
    }

    public void setTransportItemHSNOrSac(String transportItemHSNOrSac) {
        this.transportItemHSNOrSac = transportItemHSNOrSac;
    }
}
