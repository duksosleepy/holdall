package com.xor.holdall.data.repository.productrequest;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.productrequest.ProductRequest;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRequestRepository extends GWPagingSortingAndSearchRepo<ProductRequest, Long> {
}
