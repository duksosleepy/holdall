package com.xor.holdall.data.repository.customer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerShippingAddressRepository extends GWPagingSortingAndSearchRepo<CustomerShippingAddress, Long> {

}
