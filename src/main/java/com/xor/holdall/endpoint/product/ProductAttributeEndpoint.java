package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.attribute.ProductAttribute;
import com.xor.holdall.data.repository.product.attribute.ProductAttributeRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

@Endpoint
@AnonymousAllowed
public class ProductAttributeEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductAttribute, String> {

    private final ProductAttributeRepository repo;

    public ProductAttributeEndpoint(ProductAttributeRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<ProductAttribute, String> getService() {
        return FilterableCrudService.createService(repo);
    }
}
