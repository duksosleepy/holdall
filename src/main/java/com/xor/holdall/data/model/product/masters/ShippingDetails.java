package com.xor.holdall.data.model.product.masters;

import javax.persistence.Column;
import javax.persistence.Embeddable;

@Embeddable
public class ShippingDetails {
    @Column(columnDefinition = "double default 90")
    private Double length = 90d;

    @Column(columnDefinition = "double default 30")
    private Double width = 30d;

    @Column(columnDefinition = "double default 10")
    private Double height = 10d;

    @Column(columnDefinition = "double default 2000")
    private Double weight = 2000d;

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
