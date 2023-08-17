package com.xor.holdall.data.repository.product.attribute;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductAttributeRepository extends GWPagingSortingAndSearchRepo<ProductAttribute, Long> {
    public ProductAttribute findByNameIgnoreCase(String name);

    public List<ProductAttribute> findAllByShowOnUIOrderByUiOrderAsc(boolean show);
}