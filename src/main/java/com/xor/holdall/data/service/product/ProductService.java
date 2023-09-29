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
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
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
import com.xor.holdall.utils.ProductUtils;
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
            return EComAppUtils.addInventoryToPage(_repo.gwFindByFilter(ProductUtils.getApplicableFilters(filters, "price.price", "price.price")), warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(), null, null);
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Stream<Product> getProductsByFilter(ProductFilters filters, Pageable page) {
        try {
            return EComAppUtils.addInventoryToPage(_repo.gwFindByFilter(ProductUtils.getApplicableFilters(filters, "price.price", "price.price"), page).getContent(), warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(), null, null).stream();
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Stream.empty();
        }
    }

    public int countProductsByFilter(ProductFilters filters) {
        try {
            return (int) _repo.gwCountByFilter(ProductUtils.getApplicableFilters(filters, "price.price", "price.price"));
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return 0;
        }
    }


    public List<StockReportLineItem> getStockReportItemsByFilter(ProductFilters filters) {
        try {
            return EComAppUtils.convertToStockReportItem(_repo.gwFindByFilter(ProductUtils.getApplicableFilters(filters, "price.price", "price.price")),
                    warehouseRepository, inventoryTransactionRepository, filters.getWarehouse(),
                    filters.getStartDateForInventoryReport(), filters.getEndDateForInventoryReport());
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }
}