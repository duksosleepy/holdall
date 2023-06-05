package com.xor.holdall.endpoint.daybook;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.daybook.DaybookOpeningData;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionMode;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseTransactionRepository;
import com.xor.holdall.data.service.daybook.DaybookOpeningDataService;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class DaybookEndpoint {

    private final DaybookOpeningDataService openingDataService;

    private final WarehouseTransactionRepository warehouseTransactionRepository;

    private final WarehouseRepository warehouseRepository;

    public DaybookEndpoint(DaybookOpeningDataService openingDataService,
                           WarehouseTransactionRepository warehouseTransactionRepository,
                           WarehouseRepository warehouseRepository) {
        this.openingDataService = openingDataService;
        this.warehouseTransactionRepository = warehouseTransactionRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Nonnull
    public OperationResult<DaybookOpeningData> updateOpeningBalanceForToday(@Nonnull Double amount) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return OperationResult.error("Unable to find warehouse for current user");
        }

        var openingData = openingDataService.findDaybookOpeningDataForToday(warehouse.getId());
        if (Objects.isNull(openingData)) {
            openingData = new DaybookOpeningData();
            openingData.setWarehouse(warehouse);
            openingData.setApprovalStatus(ApprovalStatus.APPROVED);
            openingData.setCreatedBy(SecurityUtils.getCurrentAppUser());
        }

        openingData.setAmount(amount);
        openingData = openingDataService.save(openingData);

        return OperationResult.ok(openingData);
    }

    @Nullable
    public DaybookOpeningData getOpeningBalanceForToday() {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return null;
        }

        return openingDataService.findDaybookOpeningDataForToday(warehouse.getId());
    }

    @Nonnull
    public Double getTotalForTodayByTransactionMode(WarehouseTransactionMode transactionMode) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return 0D;
        }

        var totalCredit = warehouseTransactionRepository.findSumByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(
                WarehouseTransactionType.CREDIT,
                transactionMode, warehouse.getId(), CommonUtils.getStartOfTheDay(),
                CommonUtils.getEndOfTheDay());

        var totalDebit = warehouseTransactionRepository.findSumByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(
                WarehouseTransactionType.CREDIT,
                transactionMode, warehouse.getId(), CommonUtils.getStartOfTheDay(),
                CommonUtils.getEndOfTheDay());

        totalCredit = Objects.isNull(totalCredit) ? 0D : totalCredit;
        totalDebit = Objects.isNull(totalDebit) ? 0D : totalDebit;

        return totalCredit - totalDebit;
    }

    @Nonnull
    public Double getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType transactionType, WarehouseTransactionMode transactionMode) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return 0D;
        }

        var result = warehouseTransactionRepository.findSumByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(
                transactionType,
                transactionMode, warehouse.getId(), CommonUtils.getStartOfTheDay(),
                CommonUtils.getEndOfTheDay());

        return Objects.isNull(result) ? 0D : result;
    }

    @Nonnull
    public List<@Nonnull WarehouseTransaction> getTransactionsForToday() {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return Collections.emptyList();
        }

        return warehouseTransactionRepository.findAllByWarehouseIdAndCreationDateBetween(warehouse.getId(),
                CommonUtils.getStartOfTheDay(), CommonUtils.getEndOfTheDay());
    }
}
