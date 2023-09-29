package com.xor.holdall.data.service.salesreturn;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.config.async.ASyncUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesreturn.SalesReturn;
import com.xor.holdall.data.model.salesreturn.SalesReturnItem;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesreturn.SalesReturnRepository;
import com.xor.holdall.data.service.product.ProductService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class SalesReturnService extends AbstractEntityFilterableCrudService<SalesReturn, String> {

    private final SalesReturnRepository repo;

    private final InventoryTransactionRepository transactionRepository;

    private final ProductService productService;

    private final SalesOrderRepository orderRepository;

    private final SalesOrderItemRepository soItemRepository;

    private final ASyncUtils aSyncUtils;


    protected SalesReturnService(SalesReturnRepository repo, InventoryTransactionRepository transactionRepository,
                                 ProductService productService, SalesOrderRepository orderRepository,
                                 SalesOrderItemRepository soItemRepository, ASyncUtils aSyncUtils) {
        super(repo);
        this.repo = repo;
        this.transactionRepository = transactionRepository;
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.soItemRepository = soItemRepository;
        this.aSyncUtils = aSyncUtils;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(SalesReturn salesReturn) {
        if (StringUtils.isEmpty(salesReturn.getSalesReturnNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesReturn.setSalesReturnNo("SORET-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));

            for (SalesReturnItem item : salesReturn.getItems()) {
                if (Objects.isNull(item.getReturnReason())) {
                    item.setReturnReason(salesReturn.getReturnReason());
                }
            }
        }
    }

    private void afterSaveNew(SalesReturn salesReturn) {
        salesReturn.getForOrder().addLogEntry("Sales Return " + salesReturn.getSalesReturnNo() + " created.");
        var savedOrder = orderRepository.save(salesReturn.getForOrder());

        salesReturn.getItems().forEach(salesReturnItem -> {
            var soItem = salesReturnItem.getSoItem();
            soItem.setQuantityReturned(soItem.getQuantityReturned() + salesReturnItem.getQuantity());
            soItemRepository.save(soItem);
        });

        aSyncUtils.executeOperation(() -> {
            salesReturn.getItems().forEach(salesReturnItem -> {
                InventoryTransaction transaction = new InventoryTransaction();
                transaction.setProduct(salesReturnItem.getProduct());
                transaction.setQuantity(salesReturnItem.getQuantity());
                transaction.setWarehouse(savedOrder.getWarehouse());
                if (salesReturnItem.getReturnReason().isDamagedInventoryReason()) {
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN_DAMAGED);
                } else {
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_RETURN);
                }
                transaction.setReferenceId(salesReturnItem.getId());
                transaction.setCreationDate(LocalDateTime.now());
                this.productService.findById(salesReturnItem.getProduct().getId()).ifPresent(product -> {
                    product.setSoldTill(product.getSoldTill() - transaction.getQuantity());
                    this.productService.save(product);
                });
                transaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());

                transactionRepository.save(transaction);
            });
        });
    }

    private void afterSave(SalesReturn salesReturn) {
        if (Objects.equals(salesReturn.getApprovalStatus(), ApprovalStatus.DELETED)) {
            final long warehouseId = salesReturn.getForOrder().getWarehouse().getId();
            salesReturn.getItems().forEach(salesReturnItem -> {
                var transaction = transactionRepository.findByReferenceIdAndWarehouseId(salesReturnItem.getId(), warehouseId);
                if (Objects.nonNull(transaction)) {
                    transactionRepository.delete(transaction);
                }
            });
        }
    }

    public List<SalesReturn> findAllByForOrderId(long orderId) {
        return repo.findAllByForOrderId(orderId);
    }
}