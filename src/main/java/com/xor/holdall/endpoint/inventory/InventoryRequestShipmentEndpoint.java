package com.xor.holdall.endpoint.inventory;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipment;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.inventory.InventoryRequestRepository;
import com.xor.holdall.data.service.inventory.InventoryRequestShipmentService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InventoryRequestShipmentEndpoint extends AbstractEntityFilterableCrudEndpoint<InventoryRequestShipment, String> {

    private final InventoryRequestShipmentService service;

    private final InventoryRequestRepository inventoryRequestRepository;

    public InventoryRequestShipmentEndpoint(InventoryRequestShipmentService service,
                                            InventoryRequestRepository inventoryRequestRepository) {
        this.service = service;
        this.inventoryRequestRepository = inventoryRequestRepository;
    }

    @Override
    protected FilterableCrudService<InventoryRequestShipment, String> getService() {
        return service;
    }

    @Nonnull
    public OperationResult<Boolean> createShipment(InventoryRequestShipment shipment, long requestId) {
        var request = inventoryRequestRepository.findById(requestId).orElse(null);
        if (Objects.isNull(request)) {
            return OperationResult.error("Unable to find request");
        }

        shipment.setInventoryRequest(request);
        var result = super.update(shipment);

        if (result.isResult()) {
            return OperationResult.ok(Boolean.TRUE);
        }

        return OperationResult.error(result.getMessage());
    }

    @Override
    public void delete(@Nonnull Long id) {
       service.deleteShipmentPermanently(id);
    }
}
