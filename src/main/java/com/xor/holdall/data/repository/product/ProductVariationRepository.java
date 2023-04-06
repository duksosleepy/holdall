package com.xor.holdall.data.repository.product;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.ProductVariation;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductVariationRepository extends GWPagingSortingAndSearchRepo<ProductVariation, Long> {

}
