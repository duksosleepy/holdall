package com.xor.holdall.utils;

import com.xor.groundwork.annotations.gwsearch.GWSearchBinding;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItem;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.service.product.ProductFilters;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

public abstract class ProductUtils {
    public static GWFilter[] getApplicableFilters(ProductFilters filters,
                                                  String minPriceProperty,
                                                  String maxPriceProperty) {
        List<GWFilter> applicableFilters = new ArrayList<>();
        double maxPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMaxPrice()) ? filters.getMaxPrice() : Double.MAX_VALUE) : Double.MAX_VALUE;
        double minPrice = Objects.nonNull(filters) ? (Objects.nonNull(filters.getMinPrice()) ? filters.getMinPrice() : 0d) : 0d;

        maxPrice = maxPrice < 0 ? Double.MAX_VALUE : maxPrice;
        minPrice = minPrice < 0 ? 0d : minPrice;

        GWFilter priceMin = GWFilter.build((int) minPrice, GWSearchFilterType.GREATER_THAN_EQUALS, GWSearchBinding.AND, minPriceProperty);
        GWFilter priceMax = GWFilter.build((int) maxPrice, GWSearchFilterType.LESS_THAN_EQUALS, GWSearchBinding.OR, maxPriceProperty);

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
