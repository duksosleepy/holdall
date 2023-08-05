package com.xor.holdall.data.service.purchase;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.purchase.InventoryInward;
import com.xor.holdall.data.model.purchase.InventoryInwardItem;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.purchase.InventoryInwardRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class InventoryInwardService extends AbstractEntityFilterableCrudService<InventoryInward, String> {

    private final InventoryInwardRepository _repo;

    private final InventoryTransactionRepository transactionRepository;

    private final WarehouseRepository warehouseRepository;

    private final ProductRepository productRepository;

    protected InventoryInwardService(InventoryInwardRepository repo, InventoryTransactionRepository transactionRepository,
                                     WarehouseRepository warehouseRepository, ProductRepository productRepository) {
        super(repo);
        this._repo = repo;
        this.transactionRepository = transactionRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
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

        double subTotal = calculateSubTotal(inward);
        double totalTax = calculateTax(inward);

        inward.setSubtotal(subTotal);
        inward.setTotalTax(totalTax);
        inward.setTotal(subTotal + totalTax);
    }

    private void afterSaveNew(InventoryInward inward) {
        inward.getInventoryInwardItems().forEach(item -> {
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setProduct(item.getProduct());
            transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_GRN);
            transaction.setQuantity(item.getQuantity());
            transaction.setReferenceId(item.getId());
            transaction.setWarehouse(inward.getWarehouse());
            transaction.setCreationDate(LocalDateTime.now());
            transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUser());
            transactionRepository.save(transaction);

            var product = productRepository.findById(item.getProduct().getId()).orElse(null);
            if (Objects.nonNull(product)) {
                product.setLastPurchasePrice(item.getPrice());
                productRepository.save(product);
            }
        });
    }


    private double calculateSubTotal(InventoryInward inward) {
        double subTotal = 0d;
        for (InventoryInwardItem item : inward.getInventoryInwardItems()) {
            subTotal += this.calculateSubTotal(item);
        }

        return subTotal;
    }

    private double calculateSubTotal(InventoryInwardItem inwardItem) {
        return inwardItem.getPrice() * inwardItem.getQuantity();
    }

    private double calculateTax(InventoryInward inward) {
        double totalTax = 0d;
        for (InventoryInwardItem item : inward.getInventoryInwardItems()) {
            totalTax += this.calculateTax(item);
        }
        return totalTax;
    }

    private double calculateTax(InventoryInwardItem inwardItem) {
        return ((inwardItem.getPrice()) * (inwardItem.getTax() / 100))
                * (inwardItem.getQuantity());
    }

}
