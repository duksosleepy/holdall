package com.xor.holdall.data.service.product.dataprovider;

import com.vaadin.flow.data.provider.AbstractBackEndDataProvider;
import com.vaadin.flow.data.provider.Query;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.service.product.ProductFilters;
import com.xor.holdall.data.service.product.ProductService;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ProductFilterBasedDataProvider extends AbstractBackEndDataProvider<Product, ProductFilters> {
    private final ProductService productService;
    
    public ProductFilterBasedDataProvider(ProductService productService) {
        this.productService = productService;
    }

    @Override
    protected Stream<Product> fetchFromBackEnd(Query<Product, ProductFilters> query) {
        return productService.getProductsByFilter(query.getFilter().orElse(null));
    }

    @Override
    protected int sizeInBackEnd(Query<Product, ProductFilters> query) {
        return productService.countProductsByFilter(query.getFilter().orElse(null));
    }
}
