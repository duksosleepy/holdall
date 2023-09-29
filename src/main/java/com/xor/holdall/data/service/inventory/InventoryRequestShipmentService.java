package com.xor.holdall.data.service.inventory;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.config.async.ASyncUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipment;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipmentStatus;
import com.xor.holdall.data.repository.inventory.InventoryRequestItemRepository;
import com.xor.holdall.data.repository.inventory.InventoryRequestShipmentRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseUserRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class InventoryRequestShipmentService extends AbstractEntityFilterableCrudService<InventoryRequestShipment, String> {
    private final InventoryRequestItemRepository requestItemRepository;
    private final ASyncUtils aSyncUtils;

    private final InventoryTransactionRepository transactionRepository;

    private final WarehouseUserRepository warehouseUserRepository;

    protected InventoryRequestShipmentService(InventoryRequestShipmentRepository repo,
                                              InventoryRequestItemRepository requestItemRepository,
                                              InventoryTransactionRepository transactionRepository,
                                              WarehouseUserRepository warehouseUserRepository,
                                              ASyncUtils aSyncUtils) {
        super(repo);
        this.requestItemRepository = requestItemRepository;
        this.aSyncUtils = aSyncUtils;
        this.transactionRepository = transactionRepository;
        this.warehouseUserRepository = warehouseUserRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(InventoryRequestShipment inventoryRequestShipment) {
        inventoryRequestShipment.setShipmentStatus(InventoryRequestShipmentStatus.IN_TRANSIT);

        if (StringUtils.isEmpty(inventoryRequestShipment.getInventoryRequestShipmentNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            inventoryRequestShipment.setInventoryRequestShipmentNo("INREQSHIP-" + finYearData.getYearInStringFormat() + "-" + (getRepository().count() + 1));
        }

        if (Objects.isNull(inventoryRequestShipment.getReceiver())) {
            if (Objects.nonNull(inventoryRequestShipment.getInventoryRequest().getCreatedBy())) {
                var receiver = warehouseUserRepository.findById(inventoryRequestShipment.getInventoryRequest().getCreatedBy().getId()).orElse(null);
                if (Objects.nonNull(receiver)) {
                    inventoryRequestShipment.setReceiver(receiver);
                }
            }
        }
    }

    private void afterSaveNew(InventoryRequestShipment inventoryRequestShipment) {
        inventoryRequestShipment.getRequestShipmentItems().forEach(requestShipmentItem -> {
            var requestItem = requestShipmentItem.getRequestItem();
            requestItem.setQuantityShipped(requestItem.getQuantityShipped() + requestShipmentItem.getQuantity());
            requestItemRepository.save(requestItem);
        });

        aSyncUtils.executeOperation(() -> {
            inventoryRequestShipment.getRequestShipmentItems().forEach(requestShipmentItem -> {
                InventoryTransaction transaction = transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(requestShipmentItem.getProduct().getId(), requestShipmentItem.getId(), List.of(InventoryTransactionType.INVENTORY_OUTWARD_TRANSFER), inventoryRequestShipment.getFromWarehouse().getId());
                if (Objects.isNull(transaction)) {
                    transaction = new InventoryTransaction();
                    transaction.setProduct(requestShipmentItem.getProduct());
                    transaction.setQuantity(requestShipmentItem.getQuantity());
                    transaction.setWarehouse(inventoryRequestShipment.getFromWarehouse());
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_OUTWARD_TRANSFER);
                    transaction.setReferenceId(requestShipmentItem.getId());
                    transaction.setCreationDate(LocalDateTime.now());
                    transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                } else {
                    transaction.setQuantity(requestShipmentItem.getQuantity());
                }
                transactionRepository.save(transaction);
            });
        });
    }

    public void deleteShipmentPermanently(long shipmentId) {
        var requestShipment = this.findById(shipmentId).orElse(null);
        if (Objects.isNull(requestShipment)) {
            return;
        }

        requestShipment.getRequestShipmentItems().forEach(requestShipmentItem -> {
            var requestItem = requestShipmentItem.getRequestItem();

            InventoryTransaction transaction =
                    transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                            requestShipmentItem.getProduct().getId(),
                            requestShipmentItem.getId(),
                            List.of(InventoryTransactionType.INVENTORY_OUTWARD_TRANSFER),
                            requestShipment.getFromWarehouse().getId());

            if (Objects.nonNull(transaction)) {
                transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                transactionRepository.delete(transaction);
                transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            }

            double quantityShipped = requestItem.getQuantityShipped();
            requestItem.setQuantityShipped(quantityShipped - requestShipmentItem.getQuantity());
            requestItemRepository.save(requestItem);
        });


        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        getRepository().deleteById(shipmentId);
        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
    }
}
