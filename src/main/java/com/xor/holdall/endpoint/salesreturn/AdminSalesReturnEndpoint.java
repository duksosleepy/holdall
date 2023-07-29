package com.xor.holdall.endpoint.salesreturn;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesreturn.SalesReturn;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesreturn.SalesReturnService;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.SalesOrderUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.security.RolesAllowed;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminSalesReturnEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesReturn, String> {
    private final SalesReturnService service;

    private final SalesOrderRepository salesOrderRepository;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final ProductService productService;

    private final SalesOrderItemRepository salesOrderItemRepository;

    private final CustomerPaymentRefundRepository refundRepository;

    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    public AdminSalesReturnEndpoint(SalesReturnService service, SalesOrderRepository salesOrderRepository,
                                    InventoryTransactionRepository inventoryTransactionRepository,
                                    ProductService productService, SalesOrderItemRepository salesOrderItemRepository,
                                    CustomerPaymentRefundRepository refundRepository,
                                    WarehouseTransactionService transactionService,
                                    LoyaltyPointsTransactionService loyaltyPointsTransactionService) {
        this.service = service;
        this.salesOrderRepository = salesOrderRepository;
        this.inventoryTransactionRepository = inventoryTransactionRepository;
        this.productService = productService;
        this.salesOrderItemRepository = salesOrderItemRepository;
        this.refundRepository = refundRepository;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
    }

    @Override
    protected FilterableCrudService<SalesReturn, String> getService() {
        return service;
    }

    @Nonnull
    public OperationResult<Boolean> createNewSalesReturn(SalesReturn salesReturn, CustomerPaymentRefund refundDetails) {
        var saved = this.update(salesReturn);
        List<CustomerPaymentRefund> associatedRefunds = new ArrayList<>();

        if (saved.isOk()) {
            var salesOrder = salesOrderRepository.findById(salesReturn.getForOrder().getId()).orElse(null);
            var amountToRefund = refundDetails.getRefundAmount();
            while (amountToRefund > 0) {
                var payments = SalesOrderUtils.getPaymentsForOrder(salesOrder);
                for (CustomerPaymentApply orderPayment : payments) {
                    var payment = orderPayment.getPayment();
                    double alreadyRefunded = 0d;
                    if (CollectionUtils.isNotEmpty(payment.getRefunds())) {
                        for (CustomerPaymentRefund refund : payment.getRefunds()) {
                            alreadyRefunded += refund.getRefundAmount();
                        }
                    }

                    var canRefund = payment.getAmount() - alreadyRefunded;
                    if (canRefund > 0) {
                        CustomerPaymentRefund refund = new CustomerPaymentRefund();
                        refund.setOnOrder(salesOrder);
                        refund.setPayment(orderPayment.getPayment());
                        refund.setDescription(salesReturn.getReturnReason().getReason());
                        refund.setReferenceNo(salesOrder.getOrderNo());
                        refund.setRefundMode(refundDetails.getRefundMode());
                        refund.setCashPaidToCustomer(refundDetails.getCashPaidToCustomer());
                        refund.setCashReturned(refundDetails.getCashReturned());
                        refund.setReturnReason(salesReturn.getReturnReason());

                        if (amountToRefund > canRefund) {
                            refund.setRefundAmount(canRefund);
                            amountToRefund -= canRefund;
                        } else {
                            refund.setRefundAmount(amountToRefund);
                            amountToRefund = 0d;
                        }

                        var savedRefund = refundRepository.save(refund);
                        transactionService.saveTransactionFor(refund, WarehouseTransactionChannel.ONLINE_ORDER);
                        loyaltyPointsTransactionService.saveTransactionFor(refund);

                        associatedRefunds.add(savedRefund);
                        if (StringUtils.equals(refundDetails.getRefundMode().getPaymentMethod(), AppConstants.PAYMENT_METHOD_INSTAMOJO)) {
                            //TODO create payment gateway refund
                        }

                        if (amountToRefund <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        if (CollectionUtils.isNotEmpty(associatedRefunds)) {
            saved.getResultData().setAssociatedRefunds(associatedRefunds);
            saved = this.update(saved.getResultData());
        }

        return saved.isOk() ? OperationResult.ok(Boolean.TRUE) : OperationResult.error(saved.getMessage());
    }

    @Override
    public void delete(@Nonnull Long id) {
        var salesReturn = service.findById(id).orElse(null);
        if (Objects.isNull(salesReturn)) {
            return;
        }

        salesReturn.getForOrder().addLogEntry("Sales return " + salesReturn.getSalesReturnNo() + " is deleted");

        salesReturn.getItems().forEach(salesReturnItem -> {
            var soItem = salesReturnItem.getSoItem();

            InventoryTransactionType transactionType = null;
            if (salesReturnItem.getReturnReason().isDamagedInventoryReason()) {
                transactionType = InventoryTransactionType.INVENTORY_INWARD_RETURN_DAMAGED;
            } else {
                transactionType = InventoryTransactionType.INVENTORY_INWARD_RETURN;
            }

            var transaction = inventoryTransactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                    salesReturnItem.getProduct().getId(),
                    salesReturnItem.getId(), List.of(transactionType), salesReturn.getForOrder().getWarehouse().getId());

            if (Objects.nonNull(transaction)) {
                var product = salesReturnItem.getProduct();
                product.setSoldTill(product.getSoldTill() + transaction.getQuantity());
                this.productService.save(product);

                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                inventoryTransactionRepository.delete(transaction);
                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            }

            double quantityReturned = soItem.getQuantityReturned();
            soItem.setQuantityReturned(quantityReturned - salesReturnItem.getQuantity());
            salesOrderItemRepository.save(soItem);
        });


        salesOrderRepository.save((salesReturn.getForOrder()));

        if (CollectionUtils.isNotEmpty(salesReturn.getAssociatedRefunds())) {
            salesReturn.getAssociatedRefunds().forEach(refund -> {
                refundRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                refundRepository.delete(refund);
                refundRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            });
        }

        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        service.getRepository().deleteById(id);
        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
    }

    @Nonnull
    public List<@Nonnull SalesReturn> findAllByForOrderId(long orderId) {
        return service.findAllByForOrderId(orderId);
    }
}
