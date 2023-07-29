package com.xor.holdall.endpoint.daybook;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.daybook.DaybookOpeningData;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransaction;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseTransactionRepository;
import com.xor.holdall.data.service.daybook.DaybookOpeningDataService;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import com.xor.vaadinstarter.utils.StarterConstants;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;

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
    public Double getTotalForTodayByTransactionMode(PaymentMethod transactionMode) {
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
    public Double getTotalForTodayByTransactionTypeAndTransactionMode(WarehouseTransactionType transactionType, PaymentMethod transactionMode) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return 0D;
        }

        Double result = 0D;
        if (GWSecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE)) {
            result = warehouseTransactionRepository.getTotalByFilters(
                    transactionType,
                    transactionMode, warehouse.getId(), CommonUtils.getStartOfTheDay(),
                    CommonUtils.getEndOfTheDay(), GWSecurityUtils.getCurrentAppUser());
        } else {
            result = warehouseTransactionRepository.findSumByTransactionTypeAndTransactionModeAndWarehouseIdAndCreationDateBetween(
                    transactionType,
                    transactionMode, warehouse.getId(), CommonUtils.getStartOfTheDay(),
                    CommonUtils.getEndOfTheDay());
        }


        return Objects.isNull(result) ? 0D : result;
    }

    @Nonnull
    public List<@Nonnull WarehouseTransaction> getTransactionsForToday() {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return Collections.emptyList();
        }


        if (GWSecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE)) {
            return warehouseTransactionRepository.findAllByWarehouseIdAndCreationDateBetweenAndCreatedBy(warehouse.getId(),
                    CommonUtils.getStartOfTheDay(), CommonUtils.getEndOfTheDay(), GWSecurityUtils.getCurrentAppUser());
        }

        return warehouseTransactionRepository.findAllByWarehouseIdAndCreationDateBetween(warehouse.getId(),
                CommonUtils.getStartOfTheDay(), CommonUtils.getEndOfTheDay());
    }

    @Nonnull
    public String saveDaybookPdf(@Nonnull String pdfData) throws IOException {
        int paddingLength = 4 - (pdfData.length() % 4);
        if (paddingLength != 4) {
            pdfData = pdfData + "=".repeat(paddingLength);
        }

        byte[] decodedData = Base64.getMimeDecoder().decode(pdfData.getBytes(StandardCharsets.UTF_8));

        String filename = UUID.randomUUID().toString() + ".pdf";
//        String filePath = StarterConstants.UPLOAD_FILES_DIRECTORY + filename;
        String filePath = "/Users/shantanubhosale/Downloads/" + filename;
        Path path = Path.of(filePath);
        Files.write(path, decodedData, StandardOpenOption.CREATE);

        return filename;
    }
}
