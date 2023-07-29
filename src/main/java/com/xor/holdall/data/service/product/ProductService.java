package com.xor.holdall.data.service.product;

import com.xor.groundwork.annotations.gwsearch.GWSearchBinding;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.product.report.StockReportLineItem;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Stream;

@Service
public class ProductService extends AbstractEntityFilterableCrudService<Product, String> {

    private final ProductRepository _repo;
    private final ProductGroupRepository groupRepo;
    private final ProductCategoryRepository catRepo;
    private final InventoryTransactionRepository inventoryTransactionRepository;
    private final WarehouseRepository warehouseRepository;
    private ProductCategory uncategorized;


    public ProductService(ProductRepository repo, ProductCategoryRepository catRepo,
                          ProductGroupRepository groupRepo, InventoryTransactionRepository inventoryTransactionRepository,
                          WarehouseRepository warehouseRepository) {
        super(repo);
        this.groupRepo = groupRepo;
        this._repo = repo;
        this.catRepo = catRepo;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.warehouseRepository = warehouseRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
    }

    private void beforeSaveNew(Product save) {
        if (CollectionUtils.isEmpty(save.getProductCategory())) {
            uncategorized = getUncategorized();
            HashSet<ProductCategory> cats = new HashSet<>();
            cats.add(uncategorized);
            save.setProductCategory(cats);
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

    public Page<Product> findAllLowOnStockNoInventory(List<Warehouse> warehouses, Pageable page) {
        var lowStockThreshold = EComAppUtils.getLowStockThresholdFromAppSettings();
        if (lowStockThreshold < 0) {
            return Page.empty();
        }

        return _repo.findAllLowOnStock(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                InventoryTransactionType.getAllNonDamagedInwardTypes(), InventoryTransactionType.getAllOutwardTypes(),
                InventoryTransactionType.getAllCommittedTypes(), (double) lowStockThreshold, page);
    }

    public List<StockReportLineItem> findAllDamagedProducts(ProductFilters productFilters) {
        LocalDateTime startDate = productFilters.getStartDateForInventoryReport();
        LocalDateTime endDate = productFilters.getEndDateForInventoryReport();
        if (Objects.isNull(productFilters.getStartDateForInventoryReport())) {
            startDate = CommonUtils.getStartDateTimeFilter();
        }

        if (Objects.isNull(productFilters.getEndDateForInventoryReport())) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        String skuFilter = productFilters.getNameOrSKU();
        if (Objects.isNull(skuFilter)) {
            skuFilter = "";
        }

        List<Warehouse> warehouses = new ArrayList<>();
        Warehouse warehouse = productFilters.getWarehouse();
        if (Objects.isNull(warehouse)) {
            warehouses.addAll(CommonUtils.iterableToList(warehouseRepository.findAll()));
        } else {
            warehouses.add(warehouse);
        }

        return EComAppUtils.convertToStockReportItem(_repo.findAllDamagedProducts(skuFilter, warehouses,
                        InventoryTransactionType.getAllDamagedTypes(),
                        InventoryTransactionType.getAllDamagedOutwardDirect(),
                        startDate, endDate),
                warehouseRepository, inventoryTransactionRepository, warehouse,
                startDate, endDate);
    }

    public long countAllDamagedProducts(ProductFilters productFilters) {
        LocalDateTime startDate = productFilters.getStartDateForInventoryReport();
        LocalDateTime endDate = productFilters.getEndDateForInventoryReport();
        if (Objects.isNull(productFilters.getStartDateForInventoryReport())) {
            startDate = CommonUtils.getStartDateTimeFilter();
        }

        if (Objects.isNull(productFilters.getEndDateForInventoryReport())) {
            endDate = CommonUtils.getEndOfTheDay();
        }

        String skuFilter = productFilters.getNameOrSKU();
        if (Objects.isNull(skuFilter)) {
            skuFilter = "";
        }

        List<Warehouse> warehouses = new ArrayList<>();
        Warehouse warehouse = productFilters.getWarehouse();
        if (Objects.isNull(warehouse)) {
            warehouses.addAll(CommonUtils.iterableToList(warehouseRepository.findAll()));
        } else {
            warehouses.add(warehouse);
        }

        return _repo.countAllDamagedProducts(skuFilter, warehouses,
                InventoryTransactionType.getAllDamagedTypes(),
                InventoryTransactionType.getAllDamagedOutwardDirect(),
                startDate, endDate);
    }

    public List<Product> findAllLowOnStockWithInventory(List<Warehouse> warehouses, Pageable page) {
        var lowStockThreshold = EComAppUtils.getLowStockThresholdFromAppSettings();
        if (lowStockThreshold < 0) {
            return new ArrayList<>();
        }

        return EComAppUtils.addInventoryToPage(_repo.findAllLowOnStock(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                        InventoryTransactionType.getAllNonDamagedInwardTypes(), InventoryTransactionType.getAllOutwardTypes(),
                        InventoryTransactionType.getAllCommittedTypes(), (double) lowStockThreshold, page).getContent(),
                warehouseRepository, inventoryTransactionRepository, warehouses, null, null);
    }

    public int countLowOnStock(List<Warehouse> warehouses) {
        var lowStockThreshold = EComAppUtils.getLowStockThresholdFromAppSettings();
        if (lowStockThreshold < 0) {
            return 0;
        }

        return _repo.countLowOnStock(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                InventoryTransactionType.getAllNonDamagedInwardTypes(), InventoryTransactionType.getAllOutwardTypes(),
                InventoryTransactionType.getAllCommittedTypes(), (double) lowStockThreshold);
    }


    public List<Product> getTopSellingProducts(int limit, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        return EComAppUtils.addInventoryToPage(_repo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                        InventoryTransactionType.getAllSoldTypes(), InventoryTransactionType.getAllNonSoldTypes(), startDate, endDate, PageRequest.of(0, limit)),
                warehouseRepository, inventoryTransactionRepository, warehouses, startDate, endDate);
    }

    public List<Product> getOnlineTopSellingProducts(int limit, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        return EComAppUtils.addInventoryToPage(_repo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                        InventoryTransactionType.getAllOrderSoldTypes(), InventoryTransactionType.getAllOrderNonSoldTypes(), startDate, endDate, PageRequest.of(0, limit)),
                warehouseRepository, inventoryTransactionRepository, warehouses, startDate, endDate);
    }

    public List<Product> getOfflineTopSellingProducts(int limit, List<Warehouse> warehouses, LocalDateTime startDate, LocalDateTime endDate) {
        return EComAppUtils.addInventoryToPage(_repo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(), warehouses,
                        InventoryTransactionType.getAllInvoiceSoldTypes(), InventoryTransactionType.getAllInvoiceNonSoldTypes(), startDate, endDate, PageRequest.of(0, limit)),
                warehouseRepository, inventoryTransactionRepository, warehouses, startDate, endDate);
    }

    public List<Product> getProductsByFilterList(ProductFilters filters) {
        try {
            return EComAppUtils.addInventoryToPage(_repo.gwFindByFilter(getApplicableFilters(filters)), warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(), null, null);
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Stream<Product> getProductsByFilter(ProductFilters filters, Pageable page) {
        try {
            return EComAppUtils.addInventoryToPage(_repo.gwFindByFilter(getApplicableFilters(filters), page).getContent(), warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(), null, null).stream();
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Stream.empty();
        }
    }

    public int countProductsByFilter(ProductFilters filters) {
        try {
            return (int) _repo.gwCountByFilter(getApplicableFilters(filters));
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return 0;
        }
    }


    public List<StockReportLineItem> getStockReportItemsByFilter(ProductFilters filters) {
        try {
            return EComAppUtils.convertToStockReportItem(_repo.gwFindByFilter(getApplicableFilters(filters)),
                    warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(),
                    filters.getStartDateForInventoryReport(), filters.getEndDateForInventoryReport());
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public GWFilter[] getApplicableFilters(ProductFilters filters) {
        List<GWFilter> applicableFilters = new ArrayList<>();
        double maxPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMaxPrice()) ? filters.getMaxPrice() : Double.MAX_VALUE) : Double.MAX_VALUE;
        double minPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMinPrice()) ? filters.getMinPrice() : 0d) : 0d;

        GWFilter priceMin = GWFilter.build((int) minPrice, GWSearchFilterType.GREATER_THAN_EQUALS, GWSearchBinding.AND, "price.price");
        GWFilter priceMax = GWFilter.build((int) maxPrice, GWSearchFilterType.LESS_THAN_EQUALS, GWSearchBinding.OR, "price.price");

        if (Objects.nonNull(filters)) {
            String nameOrSKU = Objects.nonNull(filters.getNameOrSKU()) ? filters.getNameOrSKU() : "";
            Set<ProductCategory> categories = Objects.nonNull(filters.getCategories()) ? filters.getCategories() : Collections.emptySet();
            Set<Brand> brands = Objects.nonNull(filters.getBrands()) ? filters.getBrands() : Collections.emptySet();
            Set<ProductAttributeItem> attributeItems = Objects.nonNull(filters.getAttributeItems()) ? filters.getAttributeItems() : Collections.emptySet();

            GWFilter nameSKUAndBarcodeFilter = GWFilter.build(nameOrSKU, GWSearchFilterType.LIKE, GWSearchBinding.AND, "name", "sku", "barcode");
            GWFilter brandsFilter = GWFilter.build(brands, GWSearchFilterType.IN, GWSearchBinding.AND, "brand");
            List<GWFilter> attrItemsFilters = new ArrayList<>();
/*
            if (CollectionUtils.isNotEmpty(attributeItems)) {
                var iterator = filters.getAttributeItems().iterator();
                while (iterator.hasNext()) {
                    var attrItem = iterator.next();
                    GWFilter filter = GWFilter.build(attrItem.getId().toString(),
                            GWSearchFilterType.LIKE, iterator.hasNext() ? GWSearchBinding.OR : GWSearchBinding.AND,
                            "fullTextIndex");
                    attrItemsFilters.add(filter);
                }
            }
*/

            List<GWFilter> categoriesFilter = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(categories)) {
                for (ProductCategory category : categories) {
                    GWFilter filter = GWFilter.build(category, GWSearchFilterType.MEMBER_OF, GWSearchBinding.AND, "productCategory");
                    categoriesFilter.add(filter);
                }
            }


            if (StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isNotEmpty(attributeItems)) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.addAll(categoriesFilter);
                applicableFilters.add(brandsFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.addAll(categoriesFilter);
                applicableFilters.add(brandsFilter);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.addAll(categoriesFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.add(brandsFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.addAll(categoriesFilter);
                applicableFilters.add(brandsFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.addAll(categoriesFilter);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(brandsFilter);
                applicableFilters.addAll(attrItemsFilters);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.addAll(categoriesFilter);
                applicableFilters.add(brandsFilter);
            } else if ((StringUtils.isNotBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isNotEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.addAll(categoriesFilter);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isNotEmpty(brands) && CollectionUtils.isEmpty(filters.getAttributeItems()))) {
                applicableFilters.add(brandsFilter);
            } else if ((StringUtils.isBlank(nameOrSKU) && CollectionUtils.isEmpty(categories) && CollectionUtils.isEmpty(brands) && CollectionUtils.isNotEmpty(filters.getAttributeItems()))) {
                applicableFilters.addAll(attrItemsFilters);
            }
        }

        applicableFilters.add(priceMin);
        applicableFilters.add(priceMax);

        return applicableFilters.toArray(GWFilter[]::new);
    }
}