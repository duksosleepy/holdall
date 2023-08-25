package com.xor.holdall.endpoint.carrier;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.carrier.VNPostDispatchCarrier;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.carrier.VNPostDispatchCarrierRepository;
import dev.hilla.Endpoint;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.List;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
public class VNPostDispatchCarrierEndpoint {
    private final VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository;

    @Autowired
    public VNPostDispatchCarrierEndpoint(VNPostDispatchCarrierRepository vnPostDispatchCarrierRepository) {
        this.vnPostDispatchCarrierRepository = vnPostDispatchCarrierRepository;
    }

    @Nullable
    public VNPostDispatchCarrier getVNPostCarrier() {
        List<VNPostDispatchCarrier> vnPostDispatchCarrierList = CommonUtils.iterableToList(vnPostDispatchCarrierRepository.findAll());
        if (CollectionUtils.isEmpty(vnPostDispatchCarrierList)) {
            return null;
        }

        return vnPostDispatchCarrierList.stream().findFirst().orElse(null);
    }

    public OperationResult<VNPostDispatchCarrier> save(VNPostDispatchCarrier dispatchCarrier) {
        dispatchCarrier.setName("VNPost");
        dispatchCarrier.setHasAPI(true);
        dispatchCarrier.setSelfPickup(false);
        dispatchCarrier.setShowOnPOSInvoice(true);
        VNPostDispatchCarrier save = vnPostDispatchCarrierRepository.save(dispatchCarrier);
        return OperationResult.ok(save);
    }
}
