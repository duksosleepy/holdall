package com.xor.holdall.endpoint.dashboard;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.postal.PostalState;
import dev.hilla.Nonnull;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

public class StateWiseSalesOrderData extends AbstractEntity
        implements Comparable<StateWiseSalesOrderData> {

    @Enumerated(EnumType.STRING)
    @Nonnull
    private PostalState state;

    @Nonnull
    private Double totoalValue = 0d;

    @Nonnull
    private String totoalAsCurrency = "";

    public StateWiseSalesOrderData() {
    }

    public StateWiseSalesOrderData(PostalState state, Double totoalValue,
            String totoalAsCurrency) {
        this.state = state;
        this.totoalValue = totoalValue != null ? totoalValue : 0d;
        this.totoalAsCurrency = totoalAsCurrency;
    }

    public PostalState getState() {
        return this.state;
    }

    public void setState(PostalState state) {
        this.state = state;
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
