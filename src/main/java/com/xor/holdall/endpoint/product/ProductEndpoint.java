package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.minimaldata.ProductMinimalData;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.ProductVariationRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.util.*;

@Endpoint
@AnonymousAllowed
public class ProductEndpoint {
    private final ProductService service;

    private final ProductRepository productRepository;
    private final ProductVariationRepository variationRepository;

    private final WarehouseRepository warehouseRepository;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    public ProductEndpoint(ProductService service, ProductRepository productRepository, ProductVariationRepository variationRepository, WarehouseRepository warehouseRepository, InventoryTransactionRepository inventoryTransactionRepository) {
        this.service = service;
        this.productRepository = productRepository;
        this.variationRepository = variationRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
    }

    @PermitAll
    public double getAvailableQuantityCurrentWarehouse(Long productId) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return 0;
        }

        Product product = service.findById(productId).orElse(null);
        if (product != null) {
            return EComAppUtils.getAvailableForSaleInventoryForProduct(productId, warehouse.getId(), inventoryTransactionRepository);
        }

        return 0d;
    }

    @AnonymousAllowed
    public Double getAvailableQuantity(Long productId, long warehouseId) {
        warehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        Product product = service.findById(productId).orElse(null);
        if (product != null) {
            return EComAppUtils.getAvailableForSaleInventoryForProduct(productId, warehouseId, inventoryTransactionRepository);
        }

        return 0d;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public Double getStockOnHandForProductCurrentWarehouse(Long productId) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        assert warehouse != null;

        Product product = service.findById(productId).orElse(null);
        if (product != null) {
            return EComAppUtils.getStockOnHandInventoryForProduct(productId, warehouse.getId(), inventoryTransactionRepository);
        }

        return 0d;
    }

    @PermitAll
    public Double getStockOnHandForProductAndWarehouseId(Long productId, long warehouseId) {
        warehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        Product product = service.findById(productId).orElse(null);
        if (product != null) {
            return EComAppUtils.getStockOnHandInventoryForProduct(productId, warehouseId, inventoryTransactionRepository);
        }

        return 0d;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public Page<@Nonnull ProductMinimalData> getMinProductsPaged(@Nonnull String filter, Pageable page) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        assert warehouse != null;

        if (StringUtils.isBlank(filter)) {
            return EComAppUtils.convertProductToMinData(productRepository.findAll(page), inventoryTransactionRepository, warehouse.getId(), false);
        }

        try {
            return EComAppUtils.convertProductToMinData(
                    productRepository.gwFindByFilter(Optional.of(filter), page, "name", "sku", "barcode"),
                    inventoryTransactionRepository, warehouse.getId(), false);
        } catch (UnsupportedFilterTypeException e) {
            return Page.empty();
        }
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public Page<@Nonnull ProductMinimalData> getLowOnStockItems(Warehouse warehouse, Pageable page) {
        if (Objects.isNull(warehouse)) {
            return Page.empty();
        }

        return EComAppUtils.convertProductToMinData(service.findAllLowOnStockNoInventory(List.of(warehouse), page),
                inventoryTransactionRepository, warehouse.getId(), true);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_THIRD_PARTY_COMPANY_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public int countLowOnStockItems(Warehouse warehouse) {
        if (Objects.isNull(warehouse)) {
            return 0;
        }

        return service.countLowOnStock(List.of(warehouse));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public long countProductsPaged(@Nonnull String filter) {
        if (StringUtils.isBlank(filter)) {
            return productRepository.count();
        }

        try {
            return productRepository.gwCountByFilter(Optional.of(filter), "name", "sku", "barcode");
        } catch (UnsupportedFilterTypeException e) {
            return 0;
        }
    }

    @Nullable
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public Product getProductInfo(@Nonnull Long id) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return null;
        }

        var product = productRepository.findById(id).orElse(null);
        if (Objects.isNull(product)) {
            return null;
        }

        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouse.getId());
        product = EComAppUtils.setAvailableInventoryToProduct(product, safeWarehouseId, inventoryTransactionRepository);
        assert product != null;

        return product;
    }

    @Nonnull
    @AnonymousAllowed
    public Map<@Nonnull String, @Nonnull String> getAttrItemMap(long id) {
        ProductVariation productVariation = variationRepository.findById(id).orElse(null);
        if (Objects.isNull(productVariation)) {
            return new HashMap<>();
        }

        return productVariation.getItemAttrMap();
    }
}
