package com.xor.holdall.endpoint.salesrefund;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefund;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesrefund.SalesOrderRefundService;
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
public class AdminSalesOrderRefundEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesOrderRefund, String> {
    private final SalesOrderRefundService service;

    private final SalesOrderRepository salesOrderRepository;

    private final InventoryTransactionRepository inventoryTransactionRepository;

    private final ProductService productService;

    private final SalesOrderItemRepository salesOrderItemRepository;

    private final CustomerPaymentRefundRepository refundRepository;

    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    public AdminSalesOrderRefundEndpoint(SalesOrderRefundService service, SalesOrderRepository salesOrderRepository,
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
    protected FilterableCrudService<SalesOrderRefund, String> getService() {
        return service;
    }

    @Nonnull
    public OperationResult<Boolean> createNewSalesRefund(SalesOrderRefund salesOrderRefund, CustomerPaymentRefund refundDetails) {
        var saved = this.update(salesOrderRefund);
        List<CustomerPaymentRefund> associatedRefunds = new ArrayList<>();

        if (saved.isOk()) {
            var salesOrder = salesOrderRepository.findById(salesOrderRefund.getForOrder().getId()).orElse(null);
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
                        refund.setDescription(salesOrderRefund.getRefundReason().getReason());
                        refund.setReferenceNo(salesOrder.getOrderNo());
                        refund.setRefundMode(refundDetails.getRefundMode());
                        refund.setCashPaidToCustomer(refundDetails.getCashPaidToCustomer());
                        refund.setCashReturned(refundDetails.getCashReturned());

                        if (amountToRefund > canRefund) {
                            refund.setRefundAmount(canRefund);
                            amountToRefund -= canRefund;
                        } else {
                            refund.setRefundAmount(amountToRefund);
                            amountToRefund = 0d;
                        }

                        var savedRefund = refundRepository.save(refund);
                        transactionService.saveTransactionFor(refund, WarehouseTransactionChannel.ONLINE_ORDER);

                        loyaltyPointsTransactionService.saveTransactionFor(savedRefund);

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
        var salesOrderRefund = service.findById(id).orElse(null);
        if (Objects.isNull(salesOrderRefund)) {
            return;
        }

        salesOrderRefund.getForOrder().addLogEntry("Sales refund " + salesOrderRefund.getSalesRefundNo() + " is deleted");

        salesOrderRefund.getItems().forEach(salesOrderRefundItem -> {
            var soItem = salesOrderRefundItem.getSoItem();

            InventoryTransactionType transactionType = null;
            if (salesOrderRefundItem.getRefundReason().isDamagedInventoryReason()) {
                transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND_DAMAGED;
            } else if (salesOrderRefundItem.getRefundReason().isMissingInventoryReason()) {
                transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND_MISSING;
            } else {
                transactionType = InventoryTransactionType.INVENTORY_COMMITTED_REFUND;
            }

            var transaction = inventoryTransactionRepository.findByProductIdAndReferenceIdAndTransactionTypeInAndWarehouseId(
                    salesOrderRefundItem.getProduct().getId(),
                    salesOrderRefundItem.getId(), List.of(transactionType), salesOrderRefund.getForOrder().getWarehouse().getId());

            if (Objects.nonNull(transaction)) {
                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                inventoryTransactionRepository.delete(transaction);
                inventoryTransactionRepository.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            }

            double quantityRefunded = soItem.getQuantityRefunded();
            soItem.setQuantityRefunded(quantityRefunded - salesOrderRefundItem.getQuantity());
            salesOrderItemRepository.save(soItem);
        });


        salesOrderRepository.save((salesOrderRefund.getForOrder()));

        if (CollectionUtils.isNotEmpty(salesOrderRefund.getAssociatedRefunds())) {
            salesOrderRefund.getAssociatedRefunds().forEach(refund -> {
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
    public List<@Nonnull SalesOrderRefund> findAllByForOrderId(long orderId) {
        return service.findAllByForOrderId(orderId);
    }
}
