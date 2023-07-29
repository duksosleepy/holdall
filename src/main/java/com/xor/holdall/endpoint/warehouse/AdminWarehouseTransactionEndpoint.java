package com.xor.holdall.endpoint.warehouse;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.RolesAllowed;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminWarehouseTransactionEndpoint {

    private final WarehouseTransactionService warehouseTransactionService;

    private final WarehouseRepository warehouseRepository;

    public AdminWarehouseTransactionEndpoint(WarehouseTransactionService warehouseTransactionService, WarehouseRepository warehouseRepository) {
        this.warehouseTransactionService = warehouseTransactionService;
        this.warehouseRepository = warehouseRepository;
    }

    @Nonnull
    public OperationResult<WarehouseTransaction> createNewTransaction(@Nonnull  WarehouseTransaction transaction) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return OperationResult.error("Unable to find warehouse for current user");
        }

        transaction.setWarehouse(warehouse);
        transaction.setCreatedBy(Objects.requireNonNull(GWSecurityUtils.getCurrentAppUser()));
        transaction.setTransactionChannel(WarehouseTransactionChannel.DAYBOOK_TRANSACTION);
        var saved = warehouseTransactionService.save(transaction);

        if (Objects.nonNull(saved)) {
            return OperationResult.ok(saved);
        }

        return OperationResult.error("Something went wrong please try again");
    }
}
