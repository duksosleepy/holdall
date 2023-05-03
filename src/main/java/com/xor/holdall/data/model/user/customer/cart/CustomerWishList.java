package com.xor.holdall.data.model.user.customer.cart;

import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.user.customer.Customer;

import javax.annotation.Nonnull;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
public class CustomerWishList extends AuditableEntity {

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Nonnull
    @NotNull
    @ManyToMany(cascade = CascadeType.REMOVE)
    @JoinTable(name = "customer_wish_list_items")
    private Set<ProductGroup> items = new HashSet<>();

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    @Nonnull
    public Set<ProductGroup> getItems() {
        return items;
    }

    public void setItems(@Nonnull Set<ProductGroup> items) {
        this.items = items;
    }
}
