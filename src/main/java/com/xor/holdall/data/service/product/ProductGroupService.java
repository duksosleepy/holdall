package com.xor.holdall.data.service.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProductGroupService extends AbstractEntityFilterableCrudService<ProductGroup, String> {
    private final ProductGroupRepository _repo;
    private final ProductCategoryRepository catRepo;
    private final ProductRepository productRepo;
    private ProductCategory uncategorized;

    protected ProductGroupService(ProductGroupRepository repo, ProductCategoryRepository categoryRepo,
                                  ProductRepository productRepo) {
        super(repo);
        this._repo = repo;
        this.catRepo = categoryRepo;
        this.productRepo = productRepo;
        addBeforeSaveCallback(this::beforeSave);
    }

    private void beforeSave(ProductGroup save) {
        if (save.getSku() == "FX-PT-BG" || save.getSku() == "FX-SS-NB") {
            System.out.println();
        }

        if (CollectionUtils.isEmpty(save.getProductCategory())) {
            uncategorized = getUncategorized();
            HashSet<ProductCategory> cats = new HashSet<>();
            cats.add(uncategorized);
            save.setProductCategory(cats);
        }

        if (CollectionUtils.isNotEmpty(save.getVariations())) {
            save.getVariations().forEach(variation -> {
                variation.setProductCategory(save.getProductCategory());
            });
        }

        if (CollectionUtils.isNotEmpty(save.getVariations())) {
            Set<ProductVariation> variations = save.getVariations();
            for (ProductVariation productVariation : variations) {
                if (CollectionUtils.isEmpty(productVariation.getProductCategory())) {
                    uncategorized = getUncategorized();
                    HashSet<ProductCategory> cats = new HashSet<>();
                    cats.add(uncategorized);
                    productVariation.setProductCategory(cats);
                }
            }

        }
    }

    public ProductCategory getUncategorized() {
        ProductCategory category = catRepo.findByCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
        if (category == null) {
            category = new ProductCategory();
            category.setCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
            category.setShowInMenu(false);
            category.setFeatured(false);
            return catRepo.save(category);
        }

        return category;
    }

    public List<ProductGroup> findFeatured() {
        return _repo.findAllByFeaturedAndApprovalStatusInOrderByCreationDateDesc(true,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    public List<ProductGroup> findAllByName(String name) {
        return _repo.findAllByNameContainsAndApprovalStatusInOrderByCreationDateDesc(name,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    public Set<ProductGroup> getNewArrivals() {
        Set<ProductGroup> result = new HashSet<>();
        List<Product> newArrivalProducts = productRepo.findNewArrivals(ApprovalStatus.getActiveCompatibleStatus(),
                PageRequest.of(0, 10000));
        for (Product product : newArrivalProducts) {
            if (result.size() >= 8) {
                break;
            }

            if (Objects.isNull(product.getAvailableStock()) || product.getAvailableStock() <= 0) {
                continue;
            }

            ProductGroup group = _repo.findById(product.getId()).orElse(null);
            if (Objects.isNull(group)) {
                group = _repo.findAllByVariations_id(product.getId());
            }

            if (Objects.nonNull(group)) {
                result.add(group);
            }
        }

        return result;

        // return _repo.findNewArrivals(
        // ApprovalStatus.getActiveCompatibleStatus(),
        // PageRequest.ofSize(8)).getContent();
    }

    public Set<ProductGroup> getTopSellingProducts(int limit) {
        Set<ProductGroup> result = new HashSet<>();
        List<Product> topSellingProducts = productRepo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(),
                PageRequest.of(0, 10000));
        for (Product product : topSellingProducts) {
            if (result.size() >= limit) {
                break;
            }

            if (Objects.isNull(product.getAvailableStock()) || product.getAvailableStock() <= 0) {
                continue;
            }

            ProductGroup group = _repo.findById(product.getId()).orElse(null);
            if (Objects.isNull(group)) {
                group = _repo.findAllByVariations_id(product.getId());
            }

            if (Objects.nonNull(group)) {
                result.add(group);
            }
        }

        return result;
    }

    public List<ProductGroup> getByCategory(ProductCategory category) {
        List<ProductCategory> filters = new ArrayList<>();
        filters.add(category);
        filters.addAll(catRepo.findAllByParentCategoryAndApprovalStatusIn(category,
                ApprovalStatus.getActiveCompatibleStatus()));

        return _repo.findAllByProductCategoryInAndApprovalStatusIn(filters, ApprovalStatus.getActiveCompatibleStatus());
    }

    public List<ProductGroup> getByCategories(List<ProductCategory> filters) {
        List<ProductCategory> filtersFinal = new ArrayList<>();
        for (ProductCategory category : filters) {
            filtersFinal.add(category);
            filtersFinal.addAll(catRepo.findAllByParentCategoryAndApprovalStatusIn(category,
                    ApprovalStatus.getActiveCompatibleStatus()));
        }

        return _repo.findAllByProductCategoryInAndApprovalStatusIn(filtersFinal,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    public Set<ProductGroup> getByCategoryId(Long id) {
        if (Objects.isNull(id) || id < 0) {
            return _repo.findAllByApprovalStatusIn(ApprovalStatus.getActiveCompatibleStatus());
        }

        var category = catRepo.findById(id).orElse(null);
        if (Objects.isNull(category)) {
            return _repo.findAllByApprovalStatusIn(ApprovalStatus.getActiveCompatibleStatus());
        }

        List<Long> filters = new ArrayList<>();
        filters.add(category.getId());

        catRepo.findAllByParentCategoryAndApprovalStatusIn(category, ApprovalStatus.getActiveCompatibleStatus())
                .forEach(cat -> {
                    filters.add(cat.getId());
                });

        return _repo.findAllByProductCategoryIdInAndApprovalStatusIn(filters,
                ApprovalStatus.getActiveCompatibleStatus());
    }
}