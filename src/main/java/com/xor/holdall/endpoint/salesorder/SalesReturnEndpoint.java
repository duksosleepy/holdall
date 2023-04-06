package com.xor.holdall.endpoint.salesorder;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.repository.salesorder.SalesReturnRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.PermitAll;

@Endpoint
@PermitAll
public class SalesReturnEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesReturn, String> {

    private final FilterableCrudService<SalesReturn, String> salesReturnService;

    public SalesReturnEndpoint(SalesReturnRepository repo) {
        this.salesReturnService = FilterableCrudService.createService(repo);
    }

    @Override
    protected FilterableCrudService<SalesReturn, String> getService() {
        return salesReturnService;
    }

}
