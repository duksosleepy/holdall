package com.xor.holdall.data.model.dashboard;

import com.xor.holdall.data.model.user.customer.Customer;
import dev.hilla.Nonnull;

public class TopCustomerData {

    @Nonnull
    private Customer customer;

    private double total;

    public TopCustomerData(Customer customer, double total) {
        this.customer = customer;
        this.total = total;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public double getTotal() {
        return this.total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}
