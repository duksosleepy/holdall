package com.xor.holdall.data.model.product.masters;

import javax.persistence.Embeddable;

@Embeddable
public class ShippingDetails {
    private Double length = 0d;

    private Double width = 0d;

    private Double height = 0d;

    private Double weight = 0d;

    public Double getLength() {
        return this.length;
    }

    public void setLength(Double length) {
        this.length = length;
    }

    public Double getWidth() {
        return this.width;
    }

    public void setWidth(Double width) {
        this.width = width;
    }

    public Double getHeight() {
        return this.height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public Double getWeight() {
        return this.weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }
}
