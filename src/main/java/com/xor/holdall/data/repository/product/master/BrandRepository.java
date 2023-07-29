package com.xor.holdall.data.repository.product.master;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.masters.Brand;

import java.util.List;

public interface BrandRepository extends GWPagingSortingAndSearchRepo<Brand, Long> {
    public List<Brand> findAllByFeatured(boolean featured);

    public List<Brand> findAllByShowInFilters(boolean showInFilters);
}