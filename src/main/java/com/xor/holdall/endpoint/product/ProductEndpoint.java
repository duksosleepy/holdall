package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.service.product.ProductService;
import dev.hilla.Endpoint;

@Endpoint
@AnonymousAllowed
public class ProductEndpoint {
    private final ProductService service;

    public ProductEndpoint(ProductService service) {
        this.service = service;
    }

    @AnonymousAllowed
    public Double getAvailableQuantity(Long productId) {
        Product product = service.findById(productId).orElse(null);
        if (product != null) {
            return product.getAvailableStock();
        }

        return 0d;
    }

}
