package com.xor.holdall.endpoint.product;

import com.google.common.collect.Lists;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductGroupAttributeInformation;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItemType;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.minimaldata.ProductGroupMinimalData;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductGroupFiltersService;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.util.*;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class ProductGroupEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductGroup, String> {

    private final ProductGroupService service;

    private final ProductGroupFiltersService filtersService;
    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final WarehouseRepository warehouseRepository;

    public ProductGroupEndpoint(ProductGroupService service, ProductGroupFiltersService filtersService, InventoryTransactionRepository inventoryTransactionRepository, WarehouseRepository warehouseRepository) {
        this.service = service;
        this.filtersService = filtersService;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    protected FilterableCrudService<ProductGroup, String> getService() {
        return service;
    }

    @Nonnull
    public OperationResult<@Nonnull ProductGroup> updateGroup(@Nonnull ProductGroup group, List<@Nonnull ProductGroupMinimalData> relatedProducts) {
        Set<ProductGroup> finalRelatedProducts = new HashSet<>();
        if (CollectionUtils.isNotEmpty(relatedProducts)) {
            for (ProductGroupMinimalData relatedProduct : relatedProducts) {
                get(relatedProduct.getId()).ifPresent(productGroup -> {
                    if (!Objects.equals(group.getId(), productGroup.getId())) {
                        finalRelatedProducts.add(productGroup);
                    }
                });
            }
        }

        group.setRelatedProducts(finalRelatedProducts);
        return this.update(group);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public Page<@Nonnull ProductGroupMinimalData> getAllMinProductGroupsPaged(@Nonnull String filter, Pageable page) {
        return EComAppUtils.convertGroupToMinDataPaged(service.findAnyMatching(Optional.of(filter), page));
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getNewArrivals(long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getNewArrivals(safeWarehouseId), inventoryTransactionRepository, safeWarehouseId);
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
        return EComAppUtils.convertGroupToMinData(service.getTopSellingProducts(5, safeWarehouseId), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getTopSellingProductsWithLimit(int limit, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(service.getTopSellingProducts(limit, safeWarehouseId), inventoryTransactionRepository, safeWarehouseId);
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
        return getInfoWithInventory(group, warehouseId);
    }

    @AnonymousAllowed
    public @Nonnull Optional<@Nonnull ProductGroup> getProductFullInfoByPermanentLink(@Nonnull String permanentLink, long warehouseId) {
        var group = service.findAllBySeoDetailsPermanentLink(permanentLink);
        return getInfoWithInventory(group, warehouseId);
    }

    public Optional<@Nonnull ProductGroup> getInfoWithInventory(ProductGroup group, long warehouseId) {
        if (Objects.isNull(group)) {
            return Optional.empty();
        }

        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        group = EComAppUtils.setAvailableInventoryToProductGroup(group, safeWarehouseId, inventoryTransactionRepository);

        assert group != null;
        return Optional.of(group);

    }

    @AnonymousAllowed
    public @Nonnull List<@Nonnull ProductGroupMinimalData> getProductGroupsByFilter(@Nonnull ProductFilters filters, long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        return EComAppUtils.convertGroupToMinData(filtersService.findAnyMatching(Optional.of(filters)), inventoryTransactionRepository, safeWarehouseId);
    }

    @AnonymousAllowed
    public int countProductGroupsByFilter(@Nonnull ProductFilters filters, long warehouseId) {
        return filtersService.countProductsByFilter(filters);
    }

    @AnonymousAllowed
    @Nonnull
    public Set<@Nonnull ProductAttributeItem> getColorAttributes(Long productId) {
        var foundGroup = service.findById(productId).orElse(null);
        if (Objects.isNull(foundGroup) || CollectionUtils.isEmpty(foundGroup.getVariations())) {
            return Collections.emptySet();
        }

        Set<ProductAttributeItem> result = new HashSet<>();
        for (var variation :
                foundGroup.getVariations()) {
            variation.getAttributeItems().forEach(item -> {
                if (Objects.equals(item.getAttributeItemType(), ProductAttributeItemType.COLOR)) {
                    result.add(item);
                }
            });
        }

        return result;
    }

    @AnonymousAllowed
    @Nonnull
    public List<@Nonnull ProductGroupMinimalData> getRelatedProductsById(Long productId, Long warehouseId) {
        long safeWarehouseId = EComAppUtils.getWarehouseIdByIdSafe(warehouseRepository, warehouseId);
        var foundGroup = service.findById(productId).orElse(null);
        if (Objects.isNull(foundGroup) || CollectionUtils.isEmpty(foundGroup.getRelatedProducts())) {
            return Collections.emptyList();
        }

        return EComAppUtils.convertGroupToMinData(foundGroup.getRelatedProducts(), inventoryTransactionRepository, safeWarehouseId);
    }

    @PermitAll
    @Nonnull
    public SortedSet<@Nonnull ProductVariation> getVariationsForAttributeItems(ProductGroup groupInfo, List<ProductGroupAttributeInformation> attributeInformation) {
        SortedSet<ProductVariation> result = new TreeSet<>();

        List<List<ProductAttributeItem>> allSelectedAttrItemsList = new ArrayList<>();
        for (var selectedGI : attributeInformation) {
            if (CollectionUtils.isNotEmpty(selectedGI.getSelectedAttributeItems())) {
                allSelectedAttrItemsList.add(new ArrayList<>(selectedGI.getSelectedAttributeItems()));
            }
        }

        if (CollectionUtils.isNotEmpty(allSelectedAttrItemsList)) {
            List<List<ProductAttributeItem>> cartesianProduct = Lists.cartesianProduct(allSelectedAttrItemsList);
            for (var productVariationAttrItems : cartesianProduct) {
                var warehouses = CommonUtils.iterableToList(warehouseRepository.findAll());
                Set<WarehouseOpeningStock> openingStocks = new HashSet<>();
                if (CollectionUtils.isNotEmpty(warehouses)) {
                    for (var warehouse :
                            warehouses) {
                        var warehouseOp = new WarehouseOpeningStock();
                        warehouseOp.setWarehouse(warehouse);
                        warehouseOp.setStock(0D);
                        openingStocks.add(warehouseOp);
                    }

                }

                result.add(new ProductVariation(groupInfo, productVariationAttrItems, openingStocks, CommonUtils.generateUUID()));
            }
        }

        return result;
    }
}