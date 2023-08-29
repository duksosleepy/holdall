package com.xor.holdall.endpoint.settings;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.settings.FundiinPaymentGateway;
import com.xor.holdall.data.model.settings.VNPayPaymentGateway;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.settings.FundiinPaymentMethodRepository;
import com.xor.holdall.data.repository.settings.VNPayPaymentMethodRepository;
import dev.hilla.Endpoint;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.List;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class FundiinPaymentGatewayEndpoint {
    private final FundiinPaymentMethodRepository repository;

    public FundiinPaymentGatewayEndpoint(FundiinPaymentMethodRepository repository) {
        this.repository = repository;
    }

    @Nullable
    public FundiinPaymentGateway getFundiinPaymentGateway() {
        List<FundiinPaymentGateway> vnPayPaymentGateways = CommonUtils.iterableToList(repository.findAll());
        if (CollectionUtils.isEmpty(vnPayPaymentGateways)) {
            return null;
        }

        return vnPayPaymentGateways.stream().findFirst().orElse(null);
    }

    public OperationResult<FundiinPaymentGateway> save(FundiinPaymentGateway gateway) {
        gateway.setPaymentMethod("Fundiin");
        gateway.setPaymentMethodVN("Fundiin");
        gateway.setPaymentGateway(true);
        gateway.setShowOnCheckout(true);
        gateway.setPaymentGatewayFundiin(true);
        FundiinPaymentGateway save = repository.save(gateway);
        return OperationResult.ok(save);
    }
}
