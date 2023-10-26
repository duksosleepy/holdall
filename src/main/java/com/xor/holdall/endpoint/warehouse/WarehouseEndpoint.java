package com.xor.holdall.endpoint.warehouse;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.Nullable;
import java.util.List;

@Endpoint
@AnonymousAllowed
public class WarehouseEndpoint {

    private final WarehouseRepository warehouseRepository;

    public WarehouseEndpoint(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @Nonnull
    public List<@Nonnull Warehouse> getAllWarehouses() {
        return EComAppUtils.getCurrentUserWarehouses(warehouseRepository);
    }

    @Nonnull
    public List<@Nonnull Warehouse> getAllWarehousesForFrontend() {
        return warehouseRepository.findAllByShowOnFrontendAndApprovalStatusIn(true, ApprovalStatus.getActiveCompatibleStatus());
    }

    @Nullable
    public Warehouse getDefaultWarehousesForFrontend() {
        List<Warehouse> allByDefaultForFrontendAndApprovalStatus = warehouseRepository.findAllByDefaultForFrontendAndApprovalStatusIn(true, ApprovalStatus.getActiveCompatibleStatus());
        if (CollectionUtils.isNotEmpty(allByDefaultForFrontendAndApprovalStatus)) {
            return allByDefaultForFrontendAndApprovalStatus.get(0);
        }

        return null;
    }

    @Nonnull
    public Warehouse getCurrentUserWarehouses() {
        return EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
    }

    @Nonnull
    public Warehouse getById(Long id) {
        return warehouseRepository.findById(id).orElse(null);
    }

}