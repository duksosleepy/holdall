package com.xor.holdall.endpoint.salesorderpackage;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderShippingStatus;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salespackage.SalesOrderPackageService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.SalesOrderUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminSalesOrderPackageEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesOrderPackage, String> {

    private final SalesOrderPackageService service;

    private final SalesOrderRepository salesOrderRepository;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final ProductService productService;

    private final SalesOrderItemRepository salesOrderItemRepository;

    public AdminSalesOrderPackageEndpoint(SalesOrderPackageService service, SalesOrderRepository salesOrderRepository,
                                          InventoryTransactionRepository inventoryTransactionRepository,
                                          ProductService productService, SalesOrderItemRepository salesOrderItemRepository) {
        this.service = service;
        this.salesOrderRepository = salesOrderRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.productService = productService;
        this.salesOrderItemRepository = salesOrderItemRepository;
    }

    @Override
    protected FilterableCrudService<SalesOrderPackage, String> getService() {
        return service;
    }

    @Nonnull
    public OperationResult<Boolean> markPackageAsDelivered(@Nonnull long salesOrderPackageId) {
        var found = service.findById(salesOrderPackageId).orElse(null);
        if (Objects.isNull(found)) {
            return OperationResult.error("Unable to find package");
        }

        if (Objects.equals(found.getStatus(), SalesOrderPackageStatus.DELIVERED)) {
            return OperationResult.error("Package is already marked as delivered");
        }

        found.setStatus(SalesOrderPackageStatus.DELIVERED);
        var saved = service.save(found);

        saved.getForOrder().addLogEntry("Package " + saved.getPackageNo() + " marked as delivered");

        var shippingStatus = SalesOrderUtils.getShippingStatusFromOrder(saved.getForOrder());
        if (Objects.equals(shippingStatus, SalesOrderShippingStatus.SHIPPED)) {
            saved.getForOrder().setOrderStatus(SalesOrderStatus.SHIPPED);
        }

        salesOrderRepository.save((saved.getForOrder()));

        return OperationResult.ok(Boolean.TRUE);
    }

    @Override
    public void delete(@Nonnull Long id) {
        var orderPackage = service.findById(id).orElse(null);
        if (Objects.isNull(orderPackage)) {
            return;
        }

        orderPackage.getForOrder().addLogEntry("Package " + orderPackage.getPackageNo() + " is deleted");

        orderPackage.getItems().forEach(item -> {
            var soItem = item.getSoItem();

            if (Objects.equals(orderPackage.getStatus(), SalesOrderPackageStatus.SHIPPED)) {
                var transaction = inventoryTransactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                        item.getProduct().getId(),
                        item.getSoItem().getId(), List.of(InventoryTransactionType.INVENTORY_OUTWARD_SHIPPED), orderPackage.getWarehouse().getId());
                if (Objects.nonNull(transaction)) {
                    transaction.setTransactionType(InventoryTransactionType.INVENTORY_COMMITTED);
                    inventoryTransactionRepository.save(transaction);
                    var product = item.getProduct();
                    product.setSoldTill(product.getSoldTill() + transaction.getQuantity());
                    this.productService.save(product);
                }

                double quantityShipped = soItem.getQuantityShipped();
                soItem.setQuantityShipped(quantityShipped - item.getQuantity());
            }

            double quantityPackaged = soItem.getQuantityPackaged();
            soItem.setQuantityPackaged(quantityPackaged - item.getQuantity());
            salesOrderItemRepository.save(soItem);
        });


        salesOrderRepository.save((orderPackage.getForOrder()));
        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        service.getRepository().deleteById(id);
        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
    }

    @Nonnull
    public List<@Nonnull SalesOrderPackage> findAllShipped() {
        return service.findAllByStatus(List.of(SalesOrderPackageStatus.SHIPPED));
    }

    @Nonnull
    public List<@Nonnull SalesOrderPackage> findAllByStatus(@Nonnull List<@Nonnull SalesOrderPackageStatus> status) {
        return service.findAllByStatus(status);
    }

    @Nonnull
    public List<@Nonnull SalesOrderPackage> findAllByForOrderId(long salesOrderId) {
        return service.findAllByForOrderId(salesOrderId);
    }

    @Nullable
    public SalesOrder getOrderByPackageId(long salesOrderPackageId) {
        var found = service.findById(salesOrderPackageId).orElse(null);
        if (Objects.isNull(found)) {
            return null;
        }

        return found.getForOrder();
    }

}
