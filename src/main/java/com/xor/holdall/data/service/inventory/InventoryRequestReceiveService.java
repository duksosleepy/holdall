package com.xor.holdall.data.service.inventory;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.config.async.ASyncUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestReceive;
import com.xor.holdall.data.model.inventory.inventoryrequestshipment.InventoryRequestShipmentStatus;
import com.xor.holdall.data.repository.inventory.InventoryRequestReceiveRepository;
import com.xor.holdall.data.repository.inventory.InventoryRequestShipmentItemRepository;
import com.xor.holdall.data.repository.inventory.InventoryRequestShipmentRepository;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class InventoryRequestReceiveService extends AbstractEntityFilterableCrudService<InventoryRequestReceive, String> {

    private final InventoryRequestShipmentRepository shipmentRepository;
    private final InventoryRequestShipmentItemRepository shipmentItemRepository;
    private final ASyncUtils aSyncUtils;

    private final InventoryTransactionRepository transactionRepository;

    public InventoryRequestReceiveService(InventoryRequestReceiveRepository repo,
                                          InventoryRequestShipmentRepository shipmentRepository,
                                          InventoryRequestShipmentItemRepository shipmentItemRepository,
                                          ASyncUtils aSyncUtils,
                                          InventoryTransactionRepository transactionRepository) {
        super(repo);
        this.shipmentRepository = shipmentRepository;
        this.shipmentItemRepository = shipmentItemRepository;
        this.aSyncUtils = aSyncUtils;
        this.transactionRepository = transactionRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(InventoryRequestReceive inventoryRequestReceive) {
        if (StringUtils.isEmpty(inventoryRequestReceive.getInventoryRequestReceiveNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            inventoryRequestReceive.setInventoryRequestReceiveNo("INREQREC-" + finYearData.getYearInStringFormat() + "-" + (getRepository().count() + 1));
        }
    }

    private void afterSaveNew(InventoryRequestReceive inventoryRequestReceive) {
        var forShipment = inventoryRequestReceive.getForShipment();
        forShipment.setShipmentStatus(InventoryRequestShipmentStatus.RECEIVED);
        shipmentRepository.save(forShipment);

        inventoryRequestReceive.getItemsReceived().forEach(requestReceiveItem -> {
            var shipmentItem = requestReceiveItem.getShipmentItem();
            var totalRejectedNow = requestReceiveItem.getQuantityDamaged() + requestReceiveItem.getQuantityMissing();
            shipmentItem.setQuantityReceived(shipmentItem.getQuantityReceived() + requestReceiveItem.getQuantityReceived());
            shipmentItem.setQuantityRejected(shipmentItem.getQuantityRejected() + totalRejectedNow);
            shipmentItemRepository.save(shipmentItem);
        });

        aSyncUtils.executeOperation(() -> {
            inventoryRequestReceive.getItemsReceived().forEach(requestReceiveItem -> {
                InventoryTransaction transaction =
                        transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                                requestReceiveItem.getProduct().getId(),
                                requestReceiveItem.getId(),
                                List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER),
                                inventoryRequestReceive.getReceivedAt().getId());
                if (Objects.isNull(transaction)) {
                    transaction = new InventoryTransaction();
                    transaction.setProduct(requestReceiveItem.getProduct());
                    transaction.setQuantity(requestReceiveItem.getQuantityReceived());
                    transaction.setWarehouse(inventoryRequestReceive.getReceivedAt());
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_TRANSFER);
                    transaction.setReferenceId(requestReceiveItem.getId());
                    transaction.setCreationDate(LocalDateTime.now());
                    transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                } else {
                    transaction.setQuantity(requestReceiveItem.getQuantityReceived());
                }
                transactionRepository.save(transaction);

                if (requestReceiveItem.getQuantityDamaged() > 0) {
                    InventoryTransaction damagedTransaction =
                            transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                                    requestReceiveItem.getProduct().getId(), requestReceiveItem.getId(),
                                    List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_DAMAGED),
                                    inventoryRequestReceive.getReceivedAt().getId());

                    if (Objects.isNull(damagedTransaction)) {
                        damagedTransaction = new InventoryTransaction();
                        damagedTransaction.setProduct(requestReceiveItem.getProduct());
                        damagedTransaction.setQuantity(requestReceiveItem.getQuantityDamaged());
                        damagedTransaction.setWarehouse(inventoryRequestReceive.getReceivedAt());
                        damagedTransaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_DAMAGED);
                        damagedTransaction.setReferenceId(requestReceiveItem.getId());
                        damagedTransaction.setCreationDate(LocalDateTime.now());
                        damagedTransaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                    } else {
                        damagedTransaction.setQuantity(requestReceiveItem.getQuantityReceived());
                    }
                    transactionRepository.save(damagedTransaction);
                }

                if (requestReceiveItem.getQuantityMissing() > 0) {
                    InventoryTransaction missingTransaction =
                            transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                                    requestReceiveItem.getProduct().getId(), requestReceiveItem.getId(),
                                    List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_MISSING),
                                    inventoryRequestReceive.getReceivedAt().getId());

                    if (Objects.isNull(missingTransaction)) {
                        missingTransaction = new InventoryTransaction();
                        missingTransaction.setProduct(requestReceiveItem.getProduct());
                        missingTransaction.setQuantity(requestReceiveItem.getQuantityMissing());
                        missingTransaction.setWarehouse(inventoryRequestReceive.getReceivedAt());
                        missingTransaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_MISSING);
                        missingTransaction.setReferenceId(requestReceiveItem.getId());
                        missingTransaction.setCreationDate(LocalDateTime.now());
                        missingTransaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                    } else {
                        missingTransaction.setQuantity(requestReceiveItem.getQuantityReceived());
                    }
                    transactionRepository.save(missingTransaction);
                }
            });
        });
    }

    public void deleteReceivePermanently(long receiveId) {
        var requestReceive = this.findById(receiveId).orElse(null);
        if (Objects.isNull(requestReceive)) {
            return;
        }

        requestReceive.getItemsReceived().forEach(receiveItem -> {
            var shipmentItem = receiveItem.getShipmentItem();

            InventoryTransaction transaction =
                    transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                            receiveItem.getProduct().getId(),
                            receiveItem.getId(),
                            List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER),
                            requestReceive.getReceivedAt().getId());

            if (Objects.nonNull(transaction)) {
                transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                transactionRepository.delete(transaction);
                transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            }

            if (receiveItem.getQuantityDamaged() > 0) {
                InventoryTransaction damagedTransaction =
                        transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                                receiveItem.getProduct().getId(), receiveItem.getId(),
                                List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_DAMAGED),
                                requestReceive.getReceivedAt().getId());

                if (Objects.nonNull(damagedTransaction)) {
                    transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                    transactionRepository.delete(damagedTransaction);
                    transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
                }
                transactionRepository.save(damagedTransaction);
            }

            if (receiveItem.getQuantityMissing() > 0) {
                InventoryTransaction damagedTransaction =
                        transactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                                receiveItem.getProduct().getId(), receiveItem.getId(),
                                List.of(InventoryTransactionType.INVENTORY_INWARD_TRANSFER_MISSING),
                                requestReceive.getReceivedAt().getId());

                if (Objects.nonNull(damagedTransaction)) {
                    transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                    transactionRepository.delete(damagedTransaction);
                    transactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
                }
                transactionRepository.save(damagedTransaction);
            }

            var totalRejected = receiveItem.getQuantityDamaged() + receiveItem.getQuantityMissing();
            shipmentItem.setQuantityReceived(shipmentItem.getQuantityReceived() - receiveItem.getQuantityReceived());
            shipmentItem.setQuantityRejected(shipmentItem.getQuantityRejected() - totalRejected);
            shipmentItemRepository.save(shipmentItem);
        });

        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        getRepository().deleteById(receiveId);
        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
    }
}
