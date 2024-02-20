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
import com.xor.holdall.data.model.saleexchange.ExchangeCartItem;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturnItem;
import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderMinimalData;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.carrier.DispatchCarrierRepository;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductVariationRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentApplyRepository;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.pdf.PackagingSlipReportService;
import com.xor.holdall.data.service.salesexchange.SalesExchangeReturnService;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.data.service.salespackage.SalesOrderPackageService;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.restdataoperations.exceptions.CustomerNotSavedException;
import com.xor.holdall.restdataoperations.exceptions.ShippingAddressNotFoundException;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentRequest;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.SalesOrderUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;

import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
        SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
public class AdminSalesOrderEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesOrder, SalesOrderFilters> {
    private final SalesOrderService service;

    private final SalesOrderPackageService packageService;
    private final SalesOrderOperations soOperations;
    private final PostalAddressRepository postalAddressRepository;
    private final SalesExchangeReturnService soReturnService;
    private final DispatchCarrierRepository carrierRepository;
    private final PackagingSlipReportService packagingSlipReportService;
    private final AppMailSenderHelper mailSenderHelper;
    private final AppSMSSenderHelper smsSenderHelper;

    private final CustomerRepository customerRepository;

    private final WarehouseRepository warehouseRepository;
    private final CustomerPaymentService customerPaymentService;

    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    private final CustomerPaymentApplyRepository customerPaymentApplyRepository;

    private final InstamojoRestDataOperations instamojoClient;

    private final ProductGroupRepository productGroupRepository;

    private final ProductVariationRepository productVariationRepository;

    private final PaymentMethodRepository paymentMethodRepository;

    @Autowired
    public AdminSalesOrderEndpoint(SalesOrderService service,
                                   SalesOrderPackageService packageService,
                                   SalesOrderOperations soOperations,
                                   PostalAddressRepository postalAddressRepository, SalesExchangeReturnService soReturnService,
                                   DispatchCarrierRepository carrierRepository,
                                   PackagingSlipReportService packagingSlipReportService,
                                   AppMailSenderHelper mailSenderHelper, AppSMSSenderHelper smsSenderHelper,
                                   InstamojoRestDataOperations instamojoClient,
                                   CustomerRepository customerRepository,
                                   CustomerPaymentService customerPaymentService,
                                   WarehouseTransactionService transactionService,
                                   LoyaltyPointsTransactionService loyaltyPointsTransactionService,
                                   CustomerPaymentApplyRepository customerPaymentApplyRepository,
                                   WarehouseRepository warehouseRepository,
                                   ProductGroupRepository productGroupRepository,
                                   ProductVariationRepository productVariationRepository,
                                   PaymentMethodRepository paymentMethodRepository) {
        this.service = service;
        this.packageService = packageService;
        this.soOperations = soOperations;
        this.postalAddressRepository = postalAddressRepository;
        this.soReturnService = soReturnService;
        this.carrierRepository = carrierRepository;
        this.packagingSlipReportService = packagingSlipReportService;
        this.mailSenderHelper = mailSenderHelper;
        this.smsSenderHelper = smsSenderHelper;
        this.instamojoClient = instamojoClient;
        this.customerPaymentService = customerPaymentService;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        this.customerPaymentApplyRepository = customerPaymentApplyRepository;
        this.customerRepository = customerRepository;
        this.warehouseRepository = warehouseRepository;
        this.productGroupRepository = productGroupRepository;
        this.productVariationRepository = productVariationRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    @Override
    public @Nonnull Optional<@Nonnull SalesOrder> get(@Nonnull Long id) {
        var foundOrder = super.get(id);
        if (foundOrder.isEmpty()) {
            return foundOrder;
        }

        var salesOrder = foundOrder.get();
        Set<SalesOrderItem> items = new HashSet<>();
        for (SalesOrderItem soItem : salesOrder.getItems()) {
            SalesOrderUtils.setAllQuantitiesToItem(soItem);
            items.add(soItem);
        }

        salesOrder.setItems(items);

        return Optional.of(salesOrder);
    }

    @Nonnull
    public SalesOrder getOrderForProcessing(@Nonnull Long id) {
        var foundOrder = super.get(id);
        if (foundOrder.isEmpty()) {
            return null;
        }

        var salesOrder = foundOrder.get();
        for (SalesOrderItem soItem : salesOrder.getItems()) {
            SalesOrderUtils.setAllQuantitiesToItem(soItem);
        }

        return salesOrder;
    }

        @Override
    protected SalesOrderService getService() {
        return this.service;
    }

    public @Nonnull List<@Nonnull SalesOrderMinimalData> listPageableMinData(@Nonnull SalesOrderFilters filter,
                                                                             Pageable pageable) {
        return EComAppUtils.convertSalesOrderToMinData(super.listPageable(filter, pageable));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public List<@Nonnull DispatchCarrier> getAllAvailableCarriers() {
        return CommonUtils.iterableToList(carrierRepository.findAllByShowOnPOSInvoice(true));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public List<@Nonnull DispatchCarrier> getAllDispatchCarriers() {
        return CommonUtils.iterableToList(carrierRepository.findAll());
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
            SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public String pullPackagingSlipForPackageId(Long id) throws IOException {
        SalesOrderPackage salesOrderPackage = this.packageService.findById(id).orElse(null);
        if (Objects.nonNull(salesOrderPackage)) {
            String packagingSlipPath = packagingSlipReportService.generatePackagingSlipFor(salesOrderPackage);
            salesOrderPackage.setPackagingSlipPath(packagingSlipPath);
            SalesOrderPackage save = this.packageService.save(salesOrderPackage);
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
    public OperationResult<SalesOrderPackage> addShippingDetailsToPackage(SOShippingDetails details, Long id) {
        SalesOrderPackage salesOrderPackage = packageService.findById(id).orElse(null);
        if (Objects.nonNull(salesOrderPackage)) {
            if (Objects.isNull(salesOrderPackage.getShippingDetails()) || Objects.isNull(salesOrderPackage.getShippingDetails().getCarrier())) {
                return soOperations.markOrderShipped(salesOrderPackage.getId(), details);
            } else {
                salesOrderPackage.setShippingDetails(details);
                var savedOrder = packageService.save(salesOrderPackage);
                return OperationResult.ok(savedOrder);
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

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public SalesOrderMinimalData cancelOrder(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            return EComAppUtils.convertSalesOrderToMinData(soOperations.cancelOrder(order.getId(),
                    "Canceled by " + SecurityUtils.getCurrentAppUser().getName()));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public SalesOrderMinimalData cancelOrderFromProcessing(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            return EComAppUtils.convertSalesOrderToMinData(soOperations.cancelOrderFromProcessing(order.getId(),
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
            return EComAppUtils.convertSalesOrderToMinData(service.save(order));
        }

        return null;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR})
    public SalesOrderMinimalData onHoldOrder(@Nonnull Long orderId) {
        var order = this.service.findById(orderId).orElse(null);
        if (Objects.nonNull(order)) {
            order.setOrderStatus(SalesOrderStatus.ON_HOLD);
            return EComAppUtils.convertSalesOrderToMinData(service.save(order));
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
                                                          long paymentMethodID) {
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

        PostalAddress shippingAddress = postalAddressRepository.findById(shippingAddressId)
                .orElse(null);
        if (Objects.isNull(shippingAddress)) {
            return OperationResult.error("No address selected");
        }

        SalesOrder placedOrder = createExchangeSalesOrder(orignalOrder, exchangeCartItems,
                shippingAddress, customerTotal, includeShipping);

        var result = OperationResult.ok(placedOrder);

        PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodID).orElse(null);
        if (Objects.isNull(paymentMethod)) {
            return OperationResult.error("No address selected");
        }

        if (customerTotal > AppConstants.MIN_EXCHANGE_AMOUNT_PAYMNET_THRESHOLD) {
            if (paymentMethod.isPaymentGateway()) {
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

    private SalesOrder createExchangeSalesOrder(SalesOrder originalOrder, List<ExchangeCartItem> exchangeCartItems,
                                                PostalAddress shippingAddress, Double customerTotal, boolean includeShipping) {
        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setIsExchangeOrder(true);
        order.setIncludeShipping(includeShipping);
        order.setCustomer(originalOrder.getCustomer());

        Set<SalesOrderItem> soItems = new HashSet<>();
        Set<SalesExchangeReturnItem> salesReturnItems = new HashSet<>();

        exchangeCartItems.forEach(item -> {
            if (!item.isSelectedForExchange()) {
                return;
            }

            SalesOrderItem soItem = new SalesOrderItem();
            soItem.setProduct(item.getExhnageItem().getProduct());
            soItem.setVariation(item.getExhnageItem().getVariation());
            soItem.setPurchasedProduct(Objects.nonNull(item.getExhnageItem().getVariation()) ? item.getExhnageItem().getVariation() : item.getExhnageItem().getProduct());
            soItem.setQuantity(item.getQuantity());

            Product prod = Objects.isNull(item.getExhnageItem().getVariation()) ? item.getExhnageItem().getProduct()
                    : item.getExhnageItem().getVariation();
            soItem.setPrice(prod.getPrice().getPrice());
            soItem.setTax(prod.getPrice().getTaxClass().getTax());
            soItems.add(soItem);

            SalesExchangeReturnItem returnItem = new SalesExchangeReturnItem();
            returnItem.setProduct(item.getSoItem().getProduct());
            returnItem.setVariation(item.getSoItem().getVariation());
            returnItem.setQuantity(item.getQuantity());
            returnItem.setSoItem(item.getSoItem());

            salesReturnItems.add(returnItem);
        });

        order.setItems(soItems);
        SalesOrder save = service.save(order);
        soOperations.orderPlaced(save.getId(), true, customerTotal);

        SalesExchangeReturn salesReturn = new SalesExchangeReturn();
        salesReturn.setForOrder(originalOrder);
        salesReturn.setPlacedOrder(save);
        salesReturn.setOrderDate(LocalDate.now());
        salesReturn.setItems(salesReturnItems);
        salesReturn.setApprovalStatus(ApprovalStatus.NEWLY_CREATED);
        salesReturn = soReturnService.save(salesReturn);

        if (Objects.nonNull(salesReturn)) {
            AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
            originalOrder.addLogEntry("Order exchange initiated, exchage order no is " + save.getOrderNo(),
                    currentAppUser.getId(),
                    currentAppUser.getUsername(),
                    currentAppUser.getName());
            service.save(originalOrder);
        }

        return save;
    }

    public OperationResult<SalesOrder> createInstamojoOrder(@Nonnull Double totalAmount, SalesOrder salesOrder) {
        try {
            if (!salesOrder.isExchangeOrder()) {
                var paymentRequest = instamojoClient.createPaymentRequest(new InstamojoPaymentRequest(salesOrder));
                salesOrder.getPaymentInfo().setOrderId(paymentRequest.getId());
                salesOrder.getPaymentInfo().setPaymentURL(paymentRequest.getLongurl());
                SalesOrder result = service.save(salesOrder);

                return OperationResult.ok(result);
            } else {
                var paymentRequest = instamojoClient
                        .createPaymentRequest(new InstamojoPaymentRequest(salesOrder, totalAmount));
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
    public OperationResult<SalesExchangeReturn> getSalesReturn(@Nonnull Long orderId) {
        SalesExchangeReturn salesReturn = this.soReturnService.findByPlacedOrderId(orderId,
                ApprovalStatus.asList());
        if (Objects.isNull(salesReturn)) {
            return OperationResult.error("No sales return associated with this order");
        }

        return OperationResult.ok(salesReturn);
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesExchangeReturn> getPendingOrApprovedSalesReturnForOrderId(@Nonnull Long orderId) {
        SalesExchangeReturn salesReturn = this.soReturnService.findByForOrderId(orderId,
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
            soOperations.approveExchangeOrderPayment(salesOrder);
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

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN,
            SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR,
            SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public @Nonnull OperationResult<SalesOrder> recordPaymentForOrder(@Nonnull Long orderId, @NotNull Double amount,
                                                                      @Nonnull PaymentMethod paymentMethod, @Nonnull String referenceId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return OperationResult.error("Order not found");
        }

        CustomerPayment payment = new CustomerPayment();
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentId(referenceId);

        payment.setCustomer(salesOrder.getCustomer());
        var saved = customerPaymentService.save(payment);

        if (Objects.equals(salesOrder.getOrderStatus(), SalesOrderStatus.PENDING_PAYMENT)) {
            soOperations.orderPaymentSuccessful(salesOrder, payment);
        } else {
            CustomerPaymentApply paymentApply = new CustomerPaymentApply();
            paymentApply.setPayment(saved);
            paymentApply.setOnOrder(salesOrder);
            paymentApply.setAmountApplied(payment.getAmount());
            var appliedPayment = customerPaymentApplyRepository.save(paymentApply);
            transactionService.saveTransactionFor(appliedPayment, WarehouseTransactionChannel.ONLINE_ORDER);
            loyaltyPointsTransactionService.saveTransactionFor(paymentApply);
            salesOrder.addLogEntry("Order Payment of Rs." + CommonUtils.formatToCurrency(payment.getAmount(), true) + " received");
        }

        this.service.save(salesOrder);
        return OperationResult.ok(salesOrder);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesOrder> placeOrderAdmin(@Nonnull List<SalesOrderItem> soItems, long customerId,
                                                       @Nonnull Long shippingAddressId,
                                                       @Nonnull PaymentMethod paymentMethod,
                                                       @Nonnull String couponApplied,
                                                       @Nonnull SOShippingDetails shippingDetails,
                                                       @Nonnull Double shippingCharges) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return OperationResult.error("Not logged in");
        }

        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return OperationResult.error("Please select warehouse");
        }

        var customer = customerRepository.findById(customerId).orElse(null);
        if (Objects.isNull(customer)) {
            return OperationResult.error("Invalid customer");
        }

        if (CollectionUtils.isNotEmpty(soItems)) {
            PostalAddress shippingAddress = postalAddressRepository.findById(shippingAddressId)
                    .orElse(null);
            if (Objects.nonNull(shippingAddress)) {
                SalesOrder placedOrder = createSalesOrder(warehouse, customer, soItems, shippingAddress,
                        paymentMethod, couponApplied, shippingCharges);

                if (Objects.nonNull(shippingDetails)) {
                    this.markAsReadyForDispatch(placedOrder.getId());
                    this.addShippingDetailsToPackage(shippingDetails, placedOrder.getId());
                }

                return OperationResult.ok(placedOrder);
            }

            return OperationResult.error("No address selected");
        } else {
            return OperationResult.error("No items in cart");
        }
    }

    private SalesOrder createSalesOrder(Warehouse warehouse, Customer customer,
                                        List<SalesOrderItem> soItems, PostalAddress shippingAddress,
                                        PaymentMethod paymentMethod, String couponApplied, Double shippingCharges) {
        Objects.requireNonNull(warehouse);

        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setWarehouse(warehouse);
        order.setOrderType(SalesOrderType.POS_ORDER);
        order.setCouponApplied(couponApplied);
        order.setCustomer(customer);
        if (Objects.isNull(shippingCharges)) {
            shippingCharges = 0D;
        }
        order.setTotalShipping(shippingCharges);

        for (SalesOrderItem soItem : soItems) {
            Product product = soItem.getPurchasedProduct();
            var variation = productVariationRepository.findById(product.getId()).orElse(null);
            if (Objects.nonNull(variation)) {
                soItem.setVariation(variation);
                soItem.setProduct(variation.getParentGroup());
            } else {
                var productGroup = productGroupRepository.findById(product.getId()).orElse(null);
                if (Objects.nonNull(productGroup)) {
                    soItem.setProduct(productGroup);
                }
            }
        }

        order.setItems(new HashSet<>(soItems));
        if (paymentMethod.isCashOnDelivery()) {
            var paymentInfo = order.getPaymentInfo();
            if (Objects.isNull(paymentInfo)) {
                paymentInfo = new PaymentInformation();
            }
            order.setPaymentInfo(paymentInfo);
        }

        SalesOrder save = service.save(order);
        soOperations.orderPlaced(save.getId(), false, 0d);
        return save;
    }


    @Nonnull
    public double getTotalPaidAmountForOrder(long salesOrderId) {
        SalesOrder salesOrder = this.service.findById(salesOrderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return 0;
        }
        return SalesOrderUtils.calculateTotalPaidAmount(salesOrder);
    }

}