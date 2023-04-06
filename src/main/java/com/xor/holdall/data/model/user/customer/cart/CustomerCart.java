package com.xor.holdall.data.model.user.customer.cart;

import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.user.customer.Customer;
import dev.hilla.Nonnull;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CustomerCart extends AuditableEntity {

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @NotNull
    @Nonnull
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "cart_id")
    private Set<@Nonnull CartItem> items = new HashSet<>();

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Set<CartItem> getItems() {
        return this.items;
    }

    public void setItems(Set<CartItem> items) {
        this.items = items;
    }
}
