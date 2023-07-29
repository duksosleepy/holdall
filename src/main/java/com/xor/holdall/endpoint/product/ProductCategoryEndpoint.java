package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.lang.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.SortedSet;

@Endpoint
@AnonymousAllowed
public class ProductCategoryEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductCategory, String> {

    private final ProductCategoryRepository repo;

    public ProductCategoryEndpoint(ProductCategoryRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<ProductCategory, String> getService() {
        return FilterableCrudService.createService(repo);
    }

    @NonNull
    public ProductCategory getById(@Nonnull Long id) {
        return repo.findById(id).orElse(null);
    }

    @NonNull
    public List<@Nonnull ProductCategory> getFeaturedCategories() {
        List<ProductCategory> featuredCat = this.repo.findAllByFeaturedEquals(true);
        featuredCat.forEach(cat -> {
            cat.setSubCategories(getSubCategories(cat));
        });

        return featuredCat;
    }

    @NonNull
    public List<@Nonnull ProductCategory> getForMenCategories() {
        return this.repo.findAllByForMenEquals(true);
    }

    @NonNull
    public List<@Nonnull ProductCategory> getForWomenCategories() {
        return this.repo.findAllByForWomenEquals(true);
    }

    @NonNull
    public List<@Nonnull ProductCategory> getForShopFilters() {
        return this.repo.findAllByShowInFilters(true);
    }

    @NonNull
    public List<@Nonnull ProductCategory> getTopSixFeaturedCategories() {
        List<ProductCategory> result = new ArrayList<>();
        List<ProductCategory> featuredCat = this.repo.findAllByFeaturedEquals(true);
        featuredCat.forEach(cat -> {
            if (result.size() > 5) {
                return;
            }
            result.add(cat);
        });

        return result;
    }


    @NonNull
    public List<@Nonnull ProductCategory> getInMenuCategories() {
        List<ProductCategory> menuCat = this.repo.findAllByShowInMenuEquals(true);
        menuCat.forEach(cat -> {
            cat.setSubCategories(getSubCategories(cat));
        });

        return menuCat;
    }

    @NonNull
    public SortedSet<@Nonnull ProductCategory> getSubCategories(@Nonnull ProductCategory parentCategory) {
        return this.repo.findAllByParentCategoryAndApprovalStatusIn(parentCategory,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    @AnonymousAllowed
    @Nullable
    public ProductCategory getParentCategory(Long categoryId) {
        var category = this.repo.findById(categoryId).orElse(null);
        if (Objects.nonNull(category)) {
            return category.getParentCategory();
        }
        return null;
    }

}
