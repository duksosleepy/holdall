package com.xor.holdall.data.service.product;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.WarehouseOpeningStock;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class ProductGroupService extends AbstractEntityFilterableCrudService<ProductGroup, String> {
    private final ProductGroupRepository _repo;
    private final ProductCategoryRepository catRepo;
    private final ProductRepository productRepo;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final WarehouseRepository warehouseRepository;
    private ProductCategory uncategorized;

    protected ProductGroupService(ProductGroupRepository repo, ProductCategoryRepository categoryRepo,
                                  ProductRepository productRepo, InventoryTransactionRepository inventoryTransactionRepository,
                                  WarehouseRepository warehouseRepository) {
        super(repo);
        this._repo = repo;
        this.catRepo = categoryRepo;
        this.productRepo = productRepo;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.warehouseRepository = warehouseRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addBeforeSaveCallback(this::beforeSave);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(ProductGroup save) {
        StringBuilder permanentLink = new StringBuilder(save.getSeoDetails().getPermanentLink());
        if (StringUtils.isBlank(save.getSeoDetails().getPermanentLink())) {
            permanentLink.append(CommonUtils.replaceWhitespaceAndHyphens(save.getName()));
        }

        var result = _repo.findAllBySeoDetailsPermanentLink(permanentLink.toString());
        if (CollectionUtils.isNotEmpty(result)) {
            permanentLink.append("_").append(result.size()).append(1);
        }

        save.getSeoDetails().setPermanentLink(permanentLink.toString());
    }


    private void beforeSave(ProductGroup save) {
        if (CollectionUtils.isEmpty(save.getProductCategory())) {
            uncategorized = getUncategorized();
            HashSet<ProductCategory> cats = new HashSet<>();
            cats.add(uncategorized);
            save.setProductCategory(cats);
        }

        Double minPrice = Double.MAX_VALUE;
        Double maxPrice = 0D;
        if (CollectionUtils.isNotEmpty(save.getVariations())) {
            save.getVariations().forEach(variation -> {
                variation.setProductCategory(save.getProductCategory());
            });

            Set<ProductVariation> variations = save.getVariations();
            for (ProductVariation productVariation : variations) {
                if (CollectionUtils.isEmpty(productVariation.getProductCategory())) {
                    uncategorized = getUncategorized();
                    HashSet<ProductCategory> cats = new HashSet<>();
                    cats.add(uncategorized);
                    productVariation.setProductCategory(cats);
                }

                if (productVariation.getPrice().getPrice() < minPrice) {
                    minPrice = productVariation.getPrice().getPrice();
                }

                if (productVariation.getPrice().getPrice() > maxPrice) {
                    maxPrice = productVariation.getPrice().getPrice();
                }
            }
        } else {
            minPrice = maxPrice = save.getPrice().getPrice();
        }

        save.setMaxPrice(maxPrice);
        save.setMinPrice(minPrice);
        save.setFullTextIndex(createFullTextIndex(save));
    }

    private void afterSave(ProductGroup afterSave) {
        var save = this._repo.findById(afterSave.getId()).orElse(null);
        if (Objects.isNull(save)) {
            return;
        }

        if (CollectionUtils.isEmpty(save.getVariations())) {
            if (CollectionUtils.isNotEmpty(save.getOpeningStock())) {
                save.getOpeningStock().forEach(opening -> {
                    createOpeningTransactionFor(save, opening);
                });
            }
        } else {
            save.getVariations().forEach(productVariation -> {
                if (CollectionUtils.isNotEmpty(productVariation.getOpeningStock())) {
                    productVariation.getOpeningStock().forEach(warehouseOpeningStock -> {
                        createOpeningTransactionFor(productVariation, warehouseOpeningStock);
                    });
                }
            });
        }
    }

    public ProductGroup findAllBySeoDetailsPermanentLink(String permanentLink) {
        Set<ProductGroup> allBySeoDetailsPermanentLink = _repo.findAllBySeoDetailsPermanentLink(permanentLink);
        if (CollectionUtils.isEmpty(allBySeoDetailsPermanentLink)) {
            return null;
        }

        return allBySeoDetailsPermanentLink.stream().findFirst().orElse(null);
    }

    public void updateFullTextIndex(ProductGroup productGroup) {
        productGroup.setFullTextIndex(createFullTextIndex(productGroup));
        this.save(productGroup);
    }

    private String createFullTextIndex(ProductGroup productGroup) {
        StringBuilder fullTextIndex = new StringBuilder();

        StringBuilder skuBuilder = new StringBuilder();
        skuBuilder.append("SKUS:").append(productGroup.getSku()).append(",");

        StringBuilder attributeItemBuilder = new StringBuilder();
        attributeItemBuilder.append("ATTRIBUTE_ITEMS:");

        if (CollectionUtils.isNotEmpty(productGroup.getVariations())) {
            var iterator = productGroup.getVariations().iterator();
            while (iterator.hasNext()) {
                var variation = iterator.next();
                skuBuilder.append(variation.getSku());

                List<String> attrItemIds = new ArrayList<>();
                for (ProductAttributeItem attributeItem : variation.getAttributeItems()) {
                    attrItemIds.add(attributeItem.getId().toString());
                }

                attributeItemBuilder.append(String.join(",", attrItemIds));

                if (iterator.hasNext()) {
                    skuBuilder.append(",");
                    attributeItemBuilder.append(",");
                }
            }
        }

        fullTextIndex.append(skuBuilder).append(":::").append(attributeItemBuilder);
        return fullTextIndex.toString();
    }

    private void createOpeningTransactionFor(Product product, WarehouseOpeningStock openingStock) {
        if (Objects.nonNull(openingStock.getStock()) && openingStock.getStock() >= 0) {
            InventoryTransaction transaction = inventoryTransactionRepository.findByProductIdAndTransactionTypeAndReferenceIdAndWarehouseId(product.getId(), InventoryTransactionType.INVENTORY_INWARD_OPENING,
                    product.getId(), openingStock.getWarehouse().getId());

            if (openingStock.getStock() <= 0) {
                if (Objects.nonNull(transaction)) {
                    inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                    inventoryTransactionRepository.delete(transaction);
                    inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
                }
            } else {
                if (Objects.isNull(transaction)) {
                    transaction = new InventoryTransaction();
                    transaction.setProduct(product);
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_OPENING);
                    transaction.setReferenceId(product.getId());
                    transaction.setWarehouse(openingStock.getWarehouse());
                    transaction.setCreationDate(LocalDateTime.now());
                    transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                }
                transaction.setQuantity(openingStock.getStock());
                inventoryTransactionRepository.save(transaction);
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

    public Set<ProductGroup> getNewArrivals(long warehouseId) {
        Set<ProductGroup> result = new HashSet<>();
        List<Product> newArrivalProducts = productRepo.findNewArrivals(ApprovalStatus.getActiveCompatibleStatus(),
                PageRequest.of(0, 10000));
        for (Product product : newArrivalProducts) {
            if (result.size() >= 8) {
                break;
            }

            var availableStock = EComAppUtils.getAvailableForSaleInventoryForProduct(product.getId(), warehouseId, inventoryTransactionRepository);
            if (Objects.isNull(availableStock) || availableStock <= 0) {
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

    public Set<ProductGroup> getTopSellingProducts(int limit, long warehouseId) {
        List<Warehouse> warehouses = new ArrayList<>();
        Warehouse warehouse = warehouseRepository.findById(warehouseId).orElse(null);
        if (Objects.isNull(warehouse)) {
            warehouses = EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
        } else {
            warehouses.add(warehouse);
        }


        Set<ProductGroup> result = new HashSet<>();
        List<Product> topSellingProducts = productRepo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                InventoryTransactionType.getAllSoldTypes(), InventoryTransactionType.getAllNonSoldTypes(),
                CommonUtils.getStartDateTimeFilter(), LocalDateTime.now(), PageRequest.of(0, 10000));
        for (Product product : topSellingProducts) {
            if (result.size() >= limit) {
                break;
            }

            var availableStock = EComAppUtils.getAvailableForSaleInventoryForProduct(product.getId(), warehouseId, inventoryTransactionRepository);
            if (Objects.isNull(availableStock) || availableStock <= 0) {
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