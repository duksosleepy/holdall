package com.xor.holdall.data.repository.product.attribute;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductAttributeItemRepository extends GWPagingSortingAndSearchRepo<ProductAttributeItem, Long> {

}
