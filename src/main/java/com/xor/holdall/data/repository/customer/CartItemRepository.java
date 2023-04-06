package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import org.springframework.stereotype.Repository;

@Repository
public interface CartItemRepository extends GWPagingSortingAndSearchRepo<CartItem, Long> {
}
