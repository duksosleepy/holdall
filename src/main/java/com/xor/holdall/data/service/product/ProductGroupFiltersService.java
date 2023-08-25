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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
            return _repo.findAll( PageRequest.of(1, 15)).getContent();
        }

        try {
            ProductFilters productFilters = filter.get();
            int limit = productFilters.getItemsLimit();
            if (limit <= 0) {
                limit = 15;
            }
            List<ProductGroup> productGroups =
                    _repo.gwFindByFilter(getApplicableFilters(productFilters), PageRequest.of(0, limit, getSortFromProductsFilter(productFilters.getSortBy()))).getContent();
            return EComAppUtils.addInventoryToProductGroupPage(productGroups, warehouseRepository, inventoryTransactionRepository);
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public Stream<ProductGroup> getProductsByFilter(ProductFilters filters) {
        try {
            int limit = filters.getItemsLimit();
            if (limit <= 0) {
                limit = 15;
            }
            List<ProductGroup> productGroups =
                    _repo.gwFindByFilter(getApplicableFilters(filters), PageRequest.of(0, limit, getSortFromProductsFilter(filters.getSortBy()))).getContent();
            return EComAppUtils.addInventoryToProductGroupPage(productGroups, warehouseRepository, inventoryTransactionRepository).stream();
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Stream.empty();
        }
    }

    private Sort getSortFromProductsFilter(String sortBy) {
        if (StringUtils.isBlank(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "lastInventoryUpdate");
        }

        switch (sortBy) {
            case "Price: High - Low": {
                return Sort.by(Sort.Direction.DESC, "maxPrice");
            }
            case "Price: Low - High": {
                return Sort.by(Sort.Direction.ASC, "minPrice");
            }
            case "Newest":
            default: {
                return Sort.by(Sort.Direction.DESC, "lastInventoryUpdate");
            }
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

        maxPrice = maxPrice < 0 ? Double.MAX_VALUE : maxPrice;
        minPrice = minPrice < 0 ? 0d : minPrice;

        GWFilter priceMin = GWFilter.build((int) minPrice, GWSearchFilterType.GREATER_THAN_EQUALS, GWSearchBinding.AND, "minPrice");
        GWFilter priceMax = GWFilter.build((int) maxPrice, GWSearchFilterType.LESS_THAN_EQUALS, GWSearchBinding.OR, "maxPrice");

        if (Objects.nonNull(filters)) {
            String nameOrSKU = Objects.nonNull(filters.getNameOrSKU()) ? filters.getNameOrSKU() : "";
            Set<ProductCategory> categories = Objects.nonNull(filters.getCategories()) ? filters.getCategories() : Collections.emptySet();
            Map<Long, List<ProductAttributeItem>> attributeItems = Objects.nonNull(filters.getAttributeItems()) ? filters.getAttributeItems() : Collections.emptyMap();

            List<GWFilter> attrItemsFilters = new ArrayList<>();

            if (!attributeItems.isEmpty()) {
                Set<Map.Entry<Long, List<ProductAttributeItem>>> entries = filters.getAttributeItems().entrySet();
                for (Map.Entry<Long, List<ProductAttributeItem>> entry : entries) {
                    var iterator = entry.getValue().iterator();
                    while (iterator.hasNext()) {
                        var attrItem = iterator.next();
                        GWFilter filter = GWFilter.build(attrItem.getId().toString(),
                                GWSearchFilterType.LIKE, iterator.hasNext() ? GWSearchBinding.OR : GWSearchBinding.AND,
                                "fullTextIndex");
                        attrItemsFilters.add(filter);
                    }
                }
                applicableFilters.addAll(attrItemsFilters);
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
                applicableFilters.addAll(categoriesFilter);
            }

            GWFilter nameSKUAndBarcodeFilter = GWFilter.build(nameOrSKU, GWSearchFilterType.LIKE, GWSearchBinding.AND, "name", "nameVN", "sku", "barcode");
            if (StringUtils.isNotBlank(nameOrSKU)) {
                applicableFilters.add(nameSKUAndBarcodeFilter);
            }

            Set<Brand> brands = Objects.nonNull(filters.getBrands()) ? filters.getBrands() : Collections.emptySet();
            if (CollectionUtils.isNotEmpty(brands)) {
                GWFilter brandsFilter = GWFilter.build(brands, GWSearchFilterType.IN, GWSearchBinding.AND, "brand");
                applicableFilters.add(brandsFilter);
            }
        }

        applicableFilters.add(priceMin);
        applicableFilters.add(priceMax);

        return applicableFilters.toArray(GWFilter[]::new);
    }
}
