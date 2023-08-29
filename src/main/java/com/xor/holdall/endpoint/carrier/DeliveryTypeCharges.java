package com.xor.holdall.endpoint.carrier;

import com.xor.holdall.data.model.salesorder.SalesOrderDeliveryType;

public class DeliveryTypeCharges {
    private SalesOrderDeliveryType deliveryType;
    private double charges;

    public SalesOrderDeliveryType getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(SalesOrderDeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }

    public double getCharges() {
        return charges;
    }

    public void setCharges(double charges) {
        this.charges = charges;
    }
}
