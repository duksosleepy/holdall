package com.xor.holdall.endpoint.product;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.product.masters.Brand;
import com.xor.holdall.data.repository.product.master.BrandRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.PermitAll;
import java.util.List;

@Endpoint
@PermitAll
public class BrandEndpoint extends AbstractEntityFilterableCrudEndpoint<Brand, String> {

    private final BrandRepository repo;

    public BrandEndpoint(BrandRepository repo) {
        this.repo = repo;
    }

    @Override
    protected FilterableCrudService<Brand, String> getService() {
        return FilterableCrudService.createService(repo);
    }

    @AnonymousAllowed
    @Override
    public @Nonnull List<@Nonnull Brand> list(String s) {
        return super.list(s);
    }
}
