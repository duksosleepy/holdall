package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.minimaldata.ProductGroupMinimalData;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.FVAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.lang.NonNull;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Set;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
public class ProductGroupEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductGroup, String> {

    private final ProductGroupService service;

    public ProductGroupEndpoint(ProductGroupService service) {
        this.service = service;
    }

    @Override
    protected FilterableCrudService<ProductGroup, String> getService() {
        return service;
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getNewArrivals() {
        return FVAppUtils.convertGroupToMinData(service.getNewArrivals());
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> findAllByName(@Nonnull String name) {
        return FVAppUtils.convertGroupToMinData(service.findAllByName(name));
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getFeaturedProducts() {
        return FVAppUtils.convertGroupToMinData(service.findFeatured());
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getTopSellingProducts() {
        return FVAppUtils.convertGroupToMinData(service.getTopSellingProducts(5));
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getTopSellingProductsWithLimit(int limit) {
        return FVAppUtils.convertGroupToMinData(service.getTopSellingProducts(limit));
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategory(@NonNull ProductCategory category) {
        return FVAppUtils.convertGroupToMinData(service.getByCategory(category));
    }

    @AnonymousAllowed
    @Nonnull
    public Set<@Nonnull ProductGroup> getByCategoryIdFullData(@Nonnull Long categoryId) {
        return service.getByCategoryId(categoryId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategoryId(@NonNull Long categoryId) {
        return FVAppUtils.convertGroupToMinData(service.getByCategoryId(categoryId));
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategories(@Nonnull List<ProductCategory> categories) {
        return FVAppUtils.convertGroupToMinData(service.getByCategories(categories));
    }
}
