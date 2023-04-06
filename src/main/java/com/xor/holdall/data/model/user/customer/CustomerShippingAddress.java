package com.xor.holdall.data.model.user.customer;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CustomerShippingAddress extends AbstractEntity implements HasRestConnectionExternalData {
    @NotNull
    @Nonnull
    private PostalAddress address;

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "customer_shipping_address_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public CustomerShippingAddress() {
    }

    public CustomerShippingAddress(PostalAddress address) {
        this.address = new PostalAddress(address);
    }

    public PostalAddress getAddress() {
        return this.address;
    }

    public void setAddress(PostalAddress address) {
        this.address = address;
    }

    public Set<RestConnectionExternalData> getRestConnectionData() {
        return this.restConnectionData;
    }

    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

}
