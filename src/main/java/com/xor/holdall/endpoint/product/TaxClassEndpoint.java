package com.xor.holdall.endpoint.product;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.TaxClass;
import com.xor.holdall.data.repository.product.master.TaxClassRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

@Endpoint
public class TaxClassEndpoint extends AbstractEntityFilterableCrudEndpoint<TaxClass, String> {

    private final TaxClassRepository repo;

    public TaxClassEndpoint(TaxClassRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<TaxClass, String> getService() {
        return FilterableCrudService.createService(repo);
    }
}
