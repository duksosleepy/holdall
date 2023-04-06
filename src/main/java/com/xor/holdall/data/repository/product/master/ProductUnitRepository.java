package com.xor.holdall.data.repository.product.master;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductUnitRepository extends GWPagingSortingAndSearchRepo<ProductUnit, Long> {
    public List<ProductUnit> findByUnitIgnoreCase(String unit);
}
