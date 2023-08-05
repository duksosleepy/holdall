package com.xor.holdall.data.service.product;

import com.xor.groundwork.annotations.gwsearch.GWSearchBinding;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Stream;

@Service
public class ProductGroupFiltersService extends AbstractEntityFilterableCrudService<ProductGroup, ProductFilters> {
    private final ProductGroupRepository _repo;

    private final WarehouseRepository warehouseRepository;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    protected ProductGroupFiltersService(ProductGroupRepository repo, WarehouseRepository warehouseRepository, InventoryTransactionRepository inventoryTransactionRepository) {
        super(repo);
        this._repo = repo;
        this.warehouseRepository = warehouseRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
    }

    @Override
    public List<ProductGroup> findAnyMatching(Optional<ProductFilters> filter) {
        if (filter.isEmpty()) {
            return Collections.emptyList();
        }

        try {
            return EComAppUtils.addInventoryToProductGroupPage(_repo.gwFindByFilter(getApplicableFilters(filter.get())), warehouseRepository, inventoryTransactionRepository);
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Stream<ProductGroup> getProductsByFilter(ProductFilters filters) {
        try {
            return EComAppUtils.addInventoryToProductGroupPage(_repo.gwFindByFilter(getApplicableFilters(filters)), warehouseRepository, inventoryTransactionRepository).stream();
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


    public GWFilter[] getApplicableFilters(ProductFilters filters) {
        List<GWFilter> applicableFilters = new ArrayList<>();
        double maxPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMaxPrice()) ? filters.getMaxPrice() : Double.MAX_VALUE) : Double.MAX_VALUE;
        double minPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMinPrice()) ? filters.getMinPrice() : 0d) : 0d;

        GWFilter priceMin = GWFilter.build((int) minPrice, GWSearchFilterType.GREATER_THAN_EQUALS, GWSearchBinding.AND, "minPrice");
        GWFilter priceMax = GWFilter.build((int) maxPrice, GWSearchFilterType.LESS_THAN_EQUALS, GWSearchBinding.OR, "maxPrice");

        if (Objects.nonNull(filters)) {
            String nameOrSKU = Objects.nonNull(filters.getNameOrSKU()) ? filters.getNameOrSKU() : "";
            Set<ProductCategory> categories = Objects.nonNull(filters.getCategories()) ? filters.getCategories() : Collections.emptySet();
            Set<Brand> brands = Objects.nonNull(filters.getBrands()) ? filters.getBrands() : Collections.emptySet();
            Set<ProductAttributeItem> attributeItems = Objects.nonNull(filters.getAttributeItems()) ? filters.getAttributeItems() : Collections.emptySet();

            GWFilter nameSKUAndBarcodeFilter = GWFilter.build(nameOrSKU, GWSearchFilterType.LIKE, GWSearchBinding.AND, "name", "sku", "barcode");
            GWFilter brandsFilter = GWFilter.build(brands, GWSearchFilterType.IN, GWSearchBinding.AND, "brand");
            List<GWFilter> attrItemsFilters = new ArrayList<>();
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

            List<GWFilter> categoriesFilter = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(categories)) {
                var iterator = categories.iterator();
                while (iterator.hasNext()) {
                    var category = iterator.next();
                    GWFilter filter = GWFilter.build(category, GWSearchFilterType.MEMBER_OF,
                            iterator.hasNext() ? GWSearchBinding.OR : GWSearchBinding.AND, "productCategory");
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
