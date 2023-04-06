package com.xor.holdall.endpoint.product;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.repository.product.master.ProductUnitRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

@Endpoint
public class ProductUnitEndpoint extends AbstractEntityFilterableCrudEndpoint<ProductUnit, String> {

    private final ProductUnitRepository repo;

    public ProductUnitEndpoint(ProductUnitRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<ProductUnit, String> getService() {
        return FilterableCrudService.createService(repo);
    }

}
