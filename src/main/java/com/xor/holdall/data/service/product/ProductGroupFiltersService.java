package com.xor.holdall.data.service.product;

import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.ProductUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
            return _repo.findAll(PageRequest.of(1, 15)).getContent();
        }

        try {
            ProductFilters productFilters = filter.get();
            int limit = productFilters.getItemsLimit();
            if (limit <= 0) {
                limit = 15;
            }
            List<ProductGroup> productGroups =
                    _repo.gwFindByFilter(ProductUtils.getApplicableFilters(productFilters, "minPrice", "maxPrice"), PageRequest.of(0, limit, getSortFromProductsFilter(productFilters.getSortBy()))).getContent();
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
                    _repo.gwFindByFilter(ProductUtils.getApplicableFilters(filters, "minPrice", "maxPrice"), PageRequest.of(0, limit, getSortFromProductsFilter(filters.getSortBy()))).getContent();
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
            return (int) _repo.gwCountByFilter(ProductUtils.getApplicableFilters(filters, "minPrice", "maxPrice"));
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return 0;
        }
    }

}
