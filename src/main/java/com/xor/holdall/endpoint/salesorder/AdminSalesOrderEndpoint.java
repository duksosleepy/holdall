package com.xor.holdall.endpoint.salesorder;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.config.AppSMSSenderHelper;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.salesorder.exchange.ExchangeCartItem;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturnItem;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderMinimalData;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.data.repository.customer.CustomerShippingAddressRepository;
import com.xor.holdall.data.service.pdf.PackagingSlipReportService;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.exchange.SalesReturnService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.restdataoperations.exceptions.CustomerNotSavedException;
import com.xor.holdall.restdataoperations.exceptions.ShippingAddressNotFoundException;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentRequest;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.FVAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR})
public class AdminSalesOrderEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesOrder, SalesOrderFilters> {
    private final SalesOrderService service;
    private final SalesOrderOperations soOperations;
    private final CustomerShippingAddressRepository shippingAddressRepo;
    private final SalesReturnService soReturnService;
    private final DispatchCarrierRepository carrierRepository;
    private final PackagingSlipReportService packagingSlipReportService;
    private final AppMailSenderHelper mailSenderHelper;
    private final AppSMSSenderHelper smsSenderHelper;
    private final InstamojoRestDataOperations instamojoClient;

    @Autowired
    public AdminSalesOrderEndpoint(SalesOrderService service, SalesOrderOperations soOperations,
                                   CustomerShippingAddressRepository shippingAddressRepo, SalesReturnService soReturnService,
                                   DispatchCarrierRepository carrierRepository,
                                   PackagingSlipReportService packagingSlipReportService,
                                   AppMailSenderHelper mailSenderHelper, AppSMSSenderHelper smsSenderHelper,
                                   InstamojoRestDataOperations instamojoClient) {
        this.service = service;
        this.soOperations = soOperations;
        this.shippingAddressRepo = shippingAddressRepo;
        this.soReturnService = soReturnService;
        this.carrierRepository = carrierRepository;
        this.packagingSlipReportService = packagingSlipReportService;
        this.mailSenderHelper = mailSenderHelper;
        this.smsSenderHelper = smsSenderHelper;
        this.instamojoClient = instamojoClient;
    }

    @Override
    protected SalesOrderService getService() {
        return this.service;
    }

    public @Nonnull List<@Nonnull SalesOrderMinimalData> listPageableMinData(@Nonnull SalesOrderFilters filter,
                                                                             Pageable pageable) {
        return FVAppUtils.convertSalesOrderToMinData(super.listPageable(filter, pageable));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public List<@Nonnull DispatchCarrier> getAllAvailableCarriers() {
        return CommonUtils.iterableToList(carrierRepository.findAll());
    }

    @Nonnull
    @PermitAll
    public String pullInvoiceForOrder(Long id) {
        SalesOrder salesOrder = this.service.findById(id).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            // Add Invoice generation
            String invoicePath = "";
            salesOrder.setInvoicePath(invoicePath);
            SalesOrder save = this.service.save(salesOrder);
            return save.getInvoicePath();
        }
        return "";
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
            SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public String pullPackagingSlipForOrder(Long id) throws IOException {
        SalesOrder salesOrder = this.service.findById(id).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            String packagingSlipPath = packagingSlipReportService.generatePackagingSlipFor(salesOrder);
            salesOrder.setPackagingSlipPath(packagingSlipPath);
            SalesOrder save = this.service.save(salesOrder);
            return save.getPackagingSlipPath();
        }
        return "";
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
            SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public boolean emailInvoiceForOrder(Long id) {
        SalesOrder salesOrder = this.service.findById(id).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            service.sendInvoiceMail(salesOrder);
        }

        return false;
    }

    @NonNull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> addShippingDetails(SOShippingDetails details, Long id) {
        SalesOrder salesOrder = this.service.findById(id).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            if (Objects.equals(salesOrder.getOrderStatus(), SalesOrderStatus.READY_FOR_DISPATCH)) {
                return soOperations.markOrderShipped(salesOrder.getId(), details);
            } else if (Objects.equals(salesOrder.getOrderStatus(), SalesOrderStatus.SHIPPED)) {
                salesOrder.setShippingDetails(details);
                var savedOrder = service.save(salesOrder);
                return OperationResult.ok(savedOrder);
            } else {
                OperationResult
                        .error("Order is not ready for dispatch yet, please mark it as ready for dispatch first");
            }
        }

        return OperationResult.error("Order not found");
    }

    @NonNull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> markAsReadyForDispatch(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            return soOperations.markOrderReadyForDispatch(order);
        }

        return null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean initiateCompleteRefund(@Nonnull Long orderId, @Nonnull String refundReason) {
        return soOperations.initateCompleteRefund(orderId, refundReason);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean initiateRefund(@Nonnull Long orderId, @Nonnull List<@Nonnull SalesOrderItem> refundItems,
                                  @Nonnull Double totalRefundAmount,
                                  @Nonnull String refundReason) {
        return soOperations.initiateRefund(orderId, refundItems, totalRefundAmount, refundReason);
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public SalesOrderMinimalData cancelOrder(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            return FVAppUtils.convertSalesOrderToMinData(soOperations.cancelOrder(order.getId(),
                    "Canceled by " + SecurityUtils.getCurrentAppUser().getName()));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public SalesOrderMinimalData cancelOrderFromProcessing(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            return FVAppUtils.convertSalesOrderToMinData(soOperations.cancelOrderFromProcessing(order.getId(),
                    "Canceled by " + SecurityUtils.getCurrentAppUser().getName()));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public SalesOrderMinimalData markOrderDelivered(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            order.setOrderStatus(SalesOrderStatus.DELIVERED);
            return FVAppUtils.convertSalesOrderToMinData(service.save(order));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
    public SalesOrderMinimalData onHoldOrder(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            order.setOrderStatus(SalesOrderStatus.ON_HOLD);
            return FVAppUtils.convertSalesOrderToMinData(service.save(order));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
    public OperationResult<SalesOrder> processPayment(@Nonnull Long orderId, @Nonnull String paymentId,
                                                      @Nonnull boolean forceBackorder, @Nonnull boolean ignoreSystemMarks) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(order)) {
            return null;
        }

        if (!forceBackorder && service.isBackOrder(order)) {
            return OperationResult.error("Stock not available");
        } else {
            if (service.isBackOrder(order)) {
                order.setBackorderStatus(SalesOrderBackorderStatus.BACK_ORDER);
            }
        }

        return soOperations.processPayment(order, paymentId, ignoreSystemMarks);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> placeExchangeOrder(@Nonnull Long orignalOrerId, @Nonnull Long shippingAddressId,
                                                          List<ExchangeCartItem> exchangeCartItems, Double customerTotal, boolean includeShipping,
                                                          String paymentMethod) {
        SalesOrder orignalOrder = service.findById(orignalOrerId).orElse(null);
        if (Objects.isNull(orignalOrder)) {
            return OperationResult.error("Orignal order not found");
        }

        if (!(orignalOrder.getOrderStatus() == SalesOrderStatus.SHIPPED
                || orignalOrder.getOrderStatus() == SalesOrderStatus.DELIVERED)) {
            return OperationResult.error("Order is not shipped or delivered, can not initate exchage");
        }

        if (CollectionUtils.isEmpty(exchangeCartItems)) {
            return OperationResult.error("No items in cart");
        }

        CustomerShippingAddress shippingAddress = shippingAddressRepo.findById(shippingAddressId)
                .orElse(null);
        if (Objects.isNull(shippingAddress)) {
            return OperationResult.error("No address selected");
        }

        SalesOrder placedOrder = createExchangeSalesOrder(orignalOrder, exchangeCartItems,
                shippingAddress.getAddress(), customerTotal, includeShipping);

        var result = OperationResult.ok(placedOrder);

        if (customerTotal > AppConstants.MIN_EXCHANGE_AMOUNT_PAYMNET_THRESHOLD) {
            if (StringUtils.equalsIgnoreCase(paymentMethod, AppConstants.PAYMENT_METHOD_INSTAMOJO)) {
                var res = this.createInstamojoOrder(customerTotal, placedOrder);
                if (res.isResult()) {
                    var instaResult = OperationResult.ok(res.getResultData());
                    instaResult.setMessage("");
                    return instaResult;
                }
            }
        } else {
            if (GWSecurityUtils.isCurrentUserHasAnyRole(SystemUserDefaultRoles.STR_ROLE_ADMIN)
                    && Objects.equals(placedOrder.getOrderStatus(), SalesOrderStatus.PENDING_FOR_APPROVAL)) {
                // soOperations.approveExchageOrderPayment(placedOrder);
                result.setMessage("");
            } else if (Objects.equals(placedOrder.getOrderStatus(), SalesOrderStatus.PENDING_FOR_APPROVAL)) {
                result.setMessage("Order is successfully placed and sent for approval, please wait for approval");
            }
        }

        return result;
    }

    private SalesOrder createExchangeSalesOrder(SalesOrder orignalOrder, List<ExchangeCartItem> exchangeCartItems,
                                                PostalAddress shippingAddress, Double customerTotal, boolean includeShipping) {
        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setIsExchangeOrder(true);
        order.setIncludeShipping(includeShipping);
        order.setCustomer(orignalOrder.getCustomer());

        Set<SalesOrderItem> soItems = new HashSet<>();
        Set<SalesReturnItem> salesReturnItems = new HashSet<>();

        exchangeCartItems.forEach(item -> {
            if (!item.isSelectedForExchange()) {
                return;
            }

            SalesOrderItem soItem = new SalesOrderItem();
            soItem.setProduct(item.getExhnageItem().getProduct());
            soItem.setVariation(item.getExhnageItem().getVariation());
            soItem.setQuantity(item.getQuantity());

            Product prod = Objects.isNull(item.getExhnageItem().getVariation()) ? item.getExhnageItem().getProduct()
                    : item.getExhnageItem().getVariation();
            soItem.setPrice(prod.getPrice().getPrice());
            soItem.setTax(prod.getPrice().getTaxClass().getTax());
            soItems.add(soItem);

            SalesReturnItem returnItem = new SalesReturnItem();
            returnItem.setProduct(item.getSoItem().getProduct());
            returnItem.setVariation(item.getSoItem().getVariation());
            returnItem.setQuantity(item.getQuantity());
            returnItem.setSoItem(item.getSoItem());

            salesReturnItems.add(returnItem);
        });

        order.setItems(soItems);
        SalesOrder save = service.save(order);
        soOperations.orderPlaced(save.getId(), true, customerTotal);

        SalesReturn salesReturn = new SalesReturn();
        salesReturn.setForOrder(orignalOrder);
        salesReturn.setPlacedOrder(save);
        salesReturn.setOrderDate(LocalDate.now());
        salesReturn.setItems(salesReturnItems);
        salesReturn.setApprovalStatus(ApprovalStatus.NEWLY_CREATED);
        salesReturn = soReturnService.save(salesReturn);

        if (Objects.nonNull(salesReturn)) {
            AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
            orignalOrder.addLogEntry("Order exchange initiated, exchage order no is " + save.getOrderNo(),
                    currentAppUser.getId(),
                    currentAppUser.getUsername(),
                    currentAppUser.getName());
            service.save(orignalOrder);
        }

        return save;
    }

    public OperationResult<SalesOrder> createInstamojoOrder(@Nonnull Double totalAmount, SalesOrder salesOrder) {
        try {
            if (!salesOrder.isExchangeOrder()) {
                var paymentRequest = instamojoClient.createPaymentRequest(new InstamojoPaymentRequest(salesOrder));
                salesOrder.getPaymentInfo().setPaymentMethod(AppConstants.PAYMENT_METHOD_INSTAMOJO);
                salesOrder.getPaymentInfo().setOrderId(paymentRequest.getId());
                salesOrder.getPaymentInfo().setPaymentURL(paymentRequest.getLongurl());
                SalesOrder result = service.save(salesOrder);

                return OperationResult.ok(result);
            } else {
                var paymentRequest = instamojoClient
                        .createPaymentRequest(new InstamojoPaymentRequest(salesOrder, totalAmount));
                salesOrder.getPaymentInfo().setPaymentMethod(AppConstants.PAYMENT_METHOD_INSTAMOJO);
                salesOrder.getPaymentInfo().setOrderId(paymentRequest.getId());
                salesOrder.getPaymentInfo().setPaymentURL(paymentRequest.getLongurl());
                SalesOrder result = service.save(salesOrder);

                return OperationResult.ok(result);
            }
        } catch (Exception e) {
            return OperationResult.error(e.getMessage());
        }
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesReturn> getSalesReturn(@Nonnull Long orderId) {
        SalesReturn salesReturn = this.soReturnService.findByPlacedOrderId(orderId,
                ApprovalStatus.asList());
        if (Objects.isNull(salesReturn)) {
            return OperationResult.error("No sales return associated with this order");
        }

        return OperationResult.ok(salesReturn);
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesReturn> getPendingOrApprovedSalesReturnForOrderId(@Nonnull Long orderId) {
        SalesReturn salesReturn = this.soReturnService.findByForOrderId(orderId,
                Arrays.asList(ApprovalStatus.PENDING_FOR_APPROVAL, ApprovalStatus.APPROVED));
        if (Objects.isNull(salesReturn)) {
            return OperationResult.error("No sales return associated with this order");
        }

        return OperationResult.ok(salesReturn);
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> approvePendingExchangeOrder(@Nonnull Long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return OperationResult.error("Order not found");
        }

        try {
            soOperations.approveExchageOrderPayment(salesOrder);
        } catch (ShippingAddressNotFoundException | CustomerNotSavedException e) {
            return OperationResult.error("Failed to create customer at ZOHO");
        }

        return OperationResult.ok(salesOrder);
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> rejectPendingExchangeOrder(@Nonnull Long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return OperationResult.error("Order not found");
        }

        soOperations.orderCancelled(salesOrder, "Exchange rejected");

        return OperationResult.ok(salesOrder);
    }
}