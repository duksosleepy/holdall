package com.xor.holdall.data.repository.product.master;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.SortedSet;

@Repository
public interface ProductCategoryRepository extends GWPagingSortingAndSearchRepo<ProductCategory, Long> {
    public Set<ProductCategory> findByParentCategory(ProductCategory category);

    public ProductCategory findByCategory(String category);

    public List<ProductCategory> findAllByFeaturedEquals(boolean featured);
    public List<ProductCategory> findAllByForMenEquals(boolean forMen);
    public List<ProductCategory> findAllByForWomenEquals(boolean forWomen);
    public List<ProductCategory> findAllByShowInFilters(boolean showInFilters);

    public List<ProductCategory> findAllByShowInMenuEquals(boolean showInMenu);

    public SortedSet<ProductCategory> findAllByParentCategoryAndApprovalStatusIn(ProductCategory parentCategory,
            List<ApprovalStatus> status);
}
