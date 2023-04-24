package com.xor.holdall.data.service.purchase;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.purchase.InventoryInward;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.purchase.InventoryInwardRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class InventoryInwardService extends AbstractEntityFilterableCrudService<InventoryInward, String> {

    private final InventoryInwardRepository _repo;

    private final InventoryTransactionRepository transactionRepository;

    private final WarehouseRepository warehouseRepository;

    protected InventoryInwardService(InventoryInwardRepository repo, InventoryTransactionRepository transactionRepository, WarehouseRepository warehouseRepository) {
        super(repo);
        this._repo = repo;
        this.transactionRepository = transactionRepository;
        this.warehouseRepository = warehouseRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(InventoryInward inward) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        Objects.requireNonNull(currentAppUser);

        inward.setCreatedBy(currentAppUser);
        inward.setLastModifiedBy(currentAppUser);
        inward.setCreationDate(LocalDateTime.now());
        inward.setLastModifiedDate(LocalDateTime.now());

        if (Objects.isNull(inward.getWarehouse())) {
            var warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
            Objects.requireNonNull(warehouse);
            
            inward.setWarehouse(warehouse);
        }

        if (StringUtils.isEmpty(inward.getInwardNo())) {
            var currentFinancialYearData = CommonUtils.getCurrentFinancialYearData();
            String soPrefix = "HDA-" + inward.getWarehouse().getCode() + "-" + currentFinancialYearData.getYearInStringFormat();
            var ordersCount = _repo.countAllByInwardDateBetweenAndWarehouseIdAndApprovalStatusIn(
                    currentFinancialYearData.getStartDate(),
                    currentFinancialYearData.getEndDate(),
                    inward.getWarehouse().getId(), ApprovalStatus.getActiveCompatibleStatus());
            inward.setInwardNo(soPrefix + "-" + (ordersCount + 1));
        }
    }

    private void afterSaveNew(InventoryInward inward) {
        inward.getInventoryInwardItems().forEach(item -> {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(item.getProduct());
            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_GRN);
            transaction.setQuantity(item.getQuantity());
            transaction.setReferenceId(item.getId());
            transaction.setWarehouse(inward.getWarehouse());
            transaction.setCreationDate(LocalDate.now());

            transactionRepository.save(transaction);
        });
    }

}
