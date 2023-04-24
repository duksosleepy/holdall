package com.xor.holdall.endpoint.salesorder;

import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import com.xor.holdall.data.repository.salesexchange.SalesExchangeReturnRepository;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;

import javax.annotation.security.PermitAll;

@Endpoint
@PermitAll
public class SalesReturnEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesExchangeReturn, String> {

    private final FilterableCrudService<SalesExchangeReturn, String> salesReturnService;

    public SalesReturnEndpoint(SalesExchangeReturnRepository repo) {
        this.salesReturnService = FilterableCrudService.createService(repo);
    }

    @Override
    protected FilterableCrudService<SalesExchangeReturn, String> getService() {
        return salesReturnService;
    }

}
