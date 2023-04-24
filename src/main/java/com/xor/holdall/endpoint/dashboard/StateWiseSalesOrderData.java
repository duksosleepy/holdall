package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.postal.PostalWard;
import dev.hilla.Nonnull;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

public class StateWiseSalesOrderData extends AbstractEntity
        implements Comparable<StateWiseSalesOrderData> {

    @Enumerated(EnumType.STRING)
    @Nonnull
    private PostalWard ward;

    @Nonnull
    private Double totoalValue = 0d;

    @Nonnull
    private String totoalAsCurrency = "";

    public StateWiseSalesOrderData() {
    }

    public StateWiseSalesOrderData(PostalWard ward, Double totalValue,
                                   String totalAsCurrency) {
        this.ward = ward;
        this.totoalValue = totalValue != null ? totalValue : 0d;
        this.totoalAsCurrency = totalAsCurrency;
    }

    public PostalWard getWard() {
        return this.ward;
    }

    public void setWard(PostalWard ward) {
        this.ward = ward;
    }

    public Double getTotoalValue() {
        return this.totoalValue;
    }

    public void setTotoalValue(Double totoalValue) {
        this.totoalValue = totoalValue;
    }

    public String getTotoalAsCurrency() {
        return this.totoalAsCurrency;
    }

    public void setTotoalAsCurrency(String totoalAsCurrency) {
        this.totoalAsCurrency = totoalAsCurrency;
    }

    @Override
    public int compareTo(StateWiseSalesOrderData o) {
        return totoalValue.compareTo(o.getTotoalValue());
    }
}
