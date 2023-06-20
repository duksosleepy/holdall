package com.xor.holdall.data.repository.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ProductGroupRepository extends GWPagingSortingAndSearchRepo<ProductGroup, Long> {

    public Set<ProductGroup> findAllBySeoDetailsPermanentLink(String permanentLink);

    public ProductGroup findAllByVariations_id(Long variationId);

    public Set<ProductGroup> findAllByApprovalStatusIn(List<ApprovalStatus> status);

    public List<ProductGroup> findAllBySkuAndApprovalStatusIn(String sku, List<ApprovalStatus> status);

    public List<ProductGroup> findAllByFeaturedAndApprovalStatusInOrderByCreationDateDesc(boolean featured,
                                                                                          List<ApprovalStatus> status);

    public List<ProductGroup> findAllByNameContainsAndApprovalStatusInOrderByCreationDateDesc(String searchTerm,
                                                                                              List<ApprovalStatus> status);

    public List<ProductGroup> findAllByProductCategoryAndApprovalStatusIn(ProductCategory category,
                                                                          List<ApprovalStatus> status);

    public List<ProductGroup> findAllByProductCategoryIdAndApprovalStatusIn(Long id, List<ApprovalStatus> status);

    public List<ProductGroup> findAllByProductCategoryInAndApprovalStatusIn(List<ProductCategory> category,
                                                                            List<ApprovalStatus> status);

    public Set<ProductGroup> findAllByProductCategoryIdInAndApprovalStatusIn(List<Long> ids,
                                                                             List<ApprovalStatus> status);

    public Page<ProductGroup> findAllBySoldTillGreaterThanAndApprovalStatusInOrderBySoldTillDesc(Double soldStill,
                                                                                                 List<ApprovalStatus> status,
                                                                                                 Pageable page);


}