package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerCartRepo extends GWPagingSortingAndSearchRepo<CustomerCart, Long> {
    public CustomerCart findByCustomerId(Long customerId);
}
