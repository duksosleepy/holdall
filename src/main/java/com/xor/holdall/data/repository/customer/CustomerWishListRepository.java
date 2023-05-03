package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.cart.CustomerWishList;

public interface CustomerWishListRepository extends GWPagingSortingAndSearchRepo<CustomerWishList, Long> {
    public CustomerWishList findByCustomerId(Long customerId);
}
