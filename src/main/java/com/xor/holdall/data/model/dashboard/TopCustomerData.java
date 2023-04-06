package com.xor.holdall.data.model.dashboard;

import com.xor.holdall.data.model.user.customer.Customer;

public class TopCustomerData {
    private Customer customer;

    private Double total;

    public TopCustomerData(Customer customer, Double total) {
        this.customer = customer;
        this.total = total;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Double getTotal() {
        return this.total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
