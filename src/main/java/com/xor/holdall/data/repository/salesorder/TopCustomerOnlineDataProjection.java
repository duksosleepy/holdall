package com.xor.holdall.data.repository.salesorder;

import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.beans.factory.annotation.Value;

public interface TopCustomerOnlineDataProjection {
    @Value("#{target.customer}")
    public Customer getCustomer();

    @Value("#{target.customer}")
    public void setCustomer(Customer customer);

    @Value("#{target.total}")
    public Double getTotal();

    @Value("#{target.total}")
    public void setTotal(Double total);
}
