package com.xor.holdall.endpoint.inventory;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestReceive;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipment;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.inventory.InventoryRequestShipmentRepository;
import com.xor.holdall.data.service.inventory.InventoryRequestReceiveService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InventoryRequestReceiveEndpoint extends
        AbstractEntityFilterableCrudEndpoint<InventoryRequestReceive, String> {

    private final InventoryRequestReceiveService service;

    private final InventoryRequestShipmentRepository shipmentRepository;

    public InventoryRequestReceiveEndpoint(InventoryRequestReceiveService service,
                                           InventoryRequestShipmentRepository shipmentRepository) {
        this.service = service;
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    protected FilterableCrudService<InventoryRequestReceive, String> getService() {
        return service;
    }



    @Nonnull
    public OperationResult<Boolean> createShipmentReceive(InventoryRequestReceive requestReceive, long requestId) {
        InventoryRequestShipment requestShipment = shipmentRepository.findById(requestId).orElse(null);
        if (Objects.isNull(requestShipment)) {
            return OperationResult.error("Unable to find shipment");
        }

        requestReceive.setForShipment(requestShipment);
        var result = super.update(requestReceive);

        if (result.isResult()) {
            return OperationResult.ok(Boolean.TRUE);
        }

        return OperationResult.error(result.getMessage());
    }

    @Override
    public void delete(@Nonnull Long id) {
       service.deleteReceivePermanently(id);
    }
}
