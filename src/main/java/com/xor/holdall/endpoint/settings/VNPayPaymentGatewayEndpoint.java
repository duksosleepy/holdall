package com.xor.holdall.endpoint.settings;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.settings.VNPayPaymentGateway;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.settings.VNPayPaymentMethodRepository;
import dev.hilla.Endpoint;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.List;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class VNPayPaymentGatewayEndpoint {
    private final VNPayPaymentMethodRepository repository;

    public VNPayPaymentGatewayEndpoint(VNPayPaymentMethodRepository repository) {
        this.repository = repository;
    }

    @Nullable
    public VNPayPaymentGateway getInstamojoPaymentGateway() {
        List<VNPayPaymentGateway> vnPayPaymentGateways = CommonUtils.iterableToList(repository.findAll());
        if (CollectionUtils.isEmpty(vnPayPaymentGateways)) {
            return null;
        }

        return vnPayPaymentGateways.stream().findFirst().orElse(null);
    }

    public OperationResult<VNPayPaymentGateway> save(VNPayPaymentGateway gateway) {
        gateway.setPaymentMethod("VNPay");
        gateway.setPaymentMethodVN("VNPay");
        gateway.setPaymentGateway(true);
        gateway.setShowOnCheckout(true);
        gateway.setPaymentGatewayVnPay(true);
        VNPayPaymentGateway save = repository.save(gateway);
        return OperationResult.ok(save);
    }
}
