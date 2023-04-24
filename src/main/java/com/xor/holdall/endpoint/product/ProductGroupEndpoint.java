package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.minimaldata.ProductGroupMinimalData;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.lang.NonNull;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class ProductGroupEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductGroup, String> {

    private final ProductGroupService service;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final WarehouseRepository warehouseRepository;

    public ProductGroupEndpoint(ProductGroupService service, InventoryTransactionRepository inventoryTransactionRepository, WarehouseRepository warehouseRepository) {
        this.service = service;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    protected FilterableCrudService<ProductGroup, String> getService() {
        return service;
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getNewArrivals(long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getNewArrivals(), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> findAllByName(@Nonnull String name, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.findAllByName(name), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getFeaturedProducts(long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.findFeatured(), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getTopSellingProducts(long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getTopSellingProducts(5), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getTopSellingProductsWithLimit(int limit, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getTopSellingProducts(limit), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategory(@NonNull ProductCategory category, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getByCategory(category), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategoryId(@NonNull Long categoryId, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getByCategoryId(categoryId), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getByCategories(@Nonnull List<ProductCategory> categories, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getByCategories(categories), inventoryTransactionRepository, safeWarehouseId);
    }

    @Override
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull Optional<@Nonnull ProductGroup> get(@Nonnull Long id) {
        return super.get(id);
    }

    @AnonymousAllowed
    public @Nonnull Optional<@Nonnull ProductGroup> getProductFullInfo(@Nonnull Long id, long warehouseId) {
        var group = super.get(id).orElse(null);
        if (Objects.isNull(group)) {
            return Optional.empty();
        }

        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        group = EComAppUtils.setAvailableInventoryToProductGroup(group, safeWarehouseId, inventoryTransactionRepository);

        assert group != null;
        return Optional.of(group);
    }
}
