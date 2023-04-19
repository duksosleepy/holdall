package com.xor.holdall.data.model.user.customer;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.postal.PostalAddress;

import javax.annotation.Nonnull;
import javax.persistence.Entity;
import javax.validation.constraints.NotNull;

@Entity
public class CustomerShippingAddress extends AbstractEntity {
    @NotNull
    @Nonnull
    private PostalAddress address;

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
}