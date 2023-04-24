package com.xor.holdall.endpoint.salesorder;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.saleexchange.ExchangeCartItem;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturnItem;
import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.salesorder.payments.PaymentMethod;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.customer.CustomerCartRepo;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesexchange.SalesExchangeReturnService;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.restdataoperations.exceptions.CustomerNotSavedException;
import com.xor.holdall.restdataoperations.exceptions.ShippingAddressNotFoundException;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentRequest;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.util.*;

@Endpoint
@PermitAll
public class SalesOrderEndpoint {
    private final SalesOrderService service;
    private final SalesOrderOperations operations;
    private final SalesExchangeReturnService salesReturnService;

    private final WarehouseRepository warehouseRepository;
    private final CustomerCartRepo cartRepo;
    private final PostalAddressRepository postalAddressRepository;
    private final CustomerRepository customerRepository;
    private final InstamojoRestDataOperations instamojoClient;

    @Autowired
    public SalesOrderEndpoint(SalesOrderService service, SalesOrderOperations operations,
                              SalesExchangeReturnService salesReturnService, WarehouseRepository warehouseRepository,
                              CustomerCartRepo cartRepo, PostalAddressRepository postalAddressRepository,
                              CustomerRepository customerRepository,
                              InstamojoRestDataOperations instamojoClient) {
        this.service = service;
        this.operations = operations;
        this.salesReturnService = salesReturnService;
        this.warehouseRepository = warehouseRepository;
        this.cartRepo = cartRepo;
        this.postalAddressRepository = postalAddressRepository;
        this.customerRepository = customerRepository;
        this.instamojoClient = instamojoClient;
    }

    @Nonnull
    public List<@Nonnull SalesOrder> getOrdersForCurrentUser(List<SalesOrderStatus> status) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return Collections.emptyList();
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return Collections.emptyList();
        }

        return service.getOrdersByCustomer(customer.getId(), status);
    }

    @Nullable
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_CUSTOMER})
    public SalesOrder getOrderForCurrentUserByOrderId(@Nonnull Long orderId) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();

        if (Objects.isNull(currentAppUser)) {
            return null;
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        var foundOrder = service.findById(orderId).orElse(null);
        if (Objects.isNull(foundOrder)) {
            return null;
        }

        if (Objects.equals(customer.getId(), foundOrder.getCustomer().getId())) {
            return foundOrder;
        }

        return null;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public List<@Nonnull SalesOrder> getOrdersByCustomer(@Nonnull List<@Nonnull SalesOrderStatus> status,
                                                         @Nonnull Long customerId) {
        return service.getOrdersByCustomer(customerId, status);
    }

    @Nonnull
    public OperationResult<SalesOrder> placeOrderForCurrentCart(@Nonnull Long shippingAddressId, long warehouseId, @Nonnull PaymentMethod paymentMethod, @Nonnull String couponApplied) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return OperationResult.error("Not logged in");
        }

        Warehouse warehouse = EComAppUtils.getWarehouseByIdSafe(warehouseRepository, warehouseId);
        if (Objects.isNull(warehouse)) {
            return OperationResult.error("Please select warehouse");
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return OperationResult.error("Not logged in as customer");
        }

        CustomerCart foundCart = cartRepo.findByCustomerId(customer.getId());
        if (Objects.nonNull(foundCart)) {
            Set<CartItem> items = foundCart.getItems();
            if (CollectionUtils.isNotEmpty(items)) {
                PostalAddress shippingAddress = postalAddressRepository.findById(shippingAddressId)
                        .orElse(null);
                if (Objects.nonNull(shippingAddress)) {
                    SalesOrder placedOrder = createSalesOrder(warehouse, items, shippingAddress, paymentMethod, couponApplied);
                    return OperationResult.ok(placedOrder);
                }

                return OperationResult.error("No address selected");
            } else {
                return OperationResult.error("No items in cart");
            }
        } else {
            return OperationResult.error("Cart not found");
        }
    }

    private SalesOrder createSalesOrder(Warehouse warehouse, Set<CartItem> items, PostalAddress shippingAddress, PaymentMethod paymentMethod, String couponApplied) {
        Objects.requireNonNull(warehouse);

        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setWarehouse(warehouse);
        order.setOrderType(SalesOrderType.ONLINE_ORDER);
        order.setCouponApplied(couponApplied);

        Set<SalesOrderItem> soItems = new HashSet<>();
        items.forEach(item -> {
            SalesOrderItem soItem = new SalesOrderItem();
            soItem.setProduct(item.getProduct());
            soItem.setVariation(item.getVariation());
            soItem.setPurchasedProduct(Objects.nonNull(item.getVariation()) ? item.getVariation() : item.getProduct());
            soItem.setQuantity(item.getQuantity());
            soItem.setDiscount(item.getDiscount());
            soItem.setCouponCodeApplied(item.getCouponCodeApplied());

            Product prod = Objects.isNull(item.getVariation()) ? item.getProduct() : item.getVariation();
            soItem.setPrice(prod.getPrice().getPrice());
            soItem.setTax(prod.getPrice().getTaxClass().getTax());
            soItems.add(soItem);
        });

        order.setItems(soItems);
        if (Objects.equals(paymentMethod, PaymentMethod.CASH_ON_DELIVERY)) {
            var paymentInfo = order.getPaymentInfo();
            if (Objects.isNull(paymentInfo)) {
                paymentInfo = new PaymentInformation();
            }

            paymentInfo.setPaymentMethod(paymentMethod);
            order.setPaymentInfo(paymentInfo);
        }

        SalesOrder save = service.save(order);
        operations.orderPlaced(save.getId(), false, 0d);

        return save;
    }

    @PermitAll
    @Nonnull
    public OperationResult<SalesOrder> createInstamojoOrder(@Nonnull Double totalAmount, SalesOrder salesOrder) {
        try {
            if (!salesOrder.isExchangeOrder()) {
                var paymentRequest = instamojoClient.createPaymentRequest(new InstamojoPaymentRequest(salesOrder));
                salesOrder.getPaymentInfo().setPaymentMethod(PaymentMethod.INSTAMOJO);
                salesOrder.getPaymentInfo().setOrderId(paymentRequest.getId());
                salesOrder.getPaymentInfo().setPaymentURL(paymentRequest.getLongurl());
                SalesOrder result = service.save(salesOrder);

                return OperationResult.ok(result);
            } else {
                var paymentRequest = instamojoClient
                        .createPaymentRequest(new InstamojoPaymentRequest(salesOrder, totalAmount));
                salesOrder.getPaymentInfo().setPaymentMethod(PaymentMethod.INSTAMOJO);
                salesOrder.getPaymentInfo().setOrderId(paymentRequest.getId());
                salesOrder.getPaymentInfo().setPaymentURL(paymentRequest.getLongurl());
                SalesOrder result = service.save(salesOrder);

                return OperationResult.ok(result);
            }
        } catch (Exception e) {
            return OperationResult.error(e.getMessage());
        }
    }

    @PermitAll
    public void hardDeleteOrder(Long orderId) {
        SalesOrder order = service.findById(orderId).orElse(null);
        if (order != null) {
            service.performHardDelete(order);
        }
    }

    // @PermitAll
    // public boolean paymentSuccessfull(SalesOrder order, String paymentId, String
    // orderId, String signature) {
    // order = service.findById(order.getId()).orElse(null);
    // if (StringUtils.isNotBlank(signature)) {
    // boolean processPaymentInfo = CustomRequestHandler.processPaymentInfo(service,
    // paymentId, orderId,
    // signature);
    // if (processPaymentInfo) {
    // operations.orderPaymentSuccessful(paymentId, signature,
    // order.getPaymentInfo().getOrderId(),
    // order.getTotalAmount());
    // }
    // } else {
    // operations.orderPaymentSuccessful(paymentId, signature,
    // order.getPaymentInfo().getOrderId(),
    // order.getTotalAmount());
    // }

    // return true;
    // }

    @PermitAll
    public OperationResult<Boolean> paymentSuccessfullRM(SalesOrder order) {
        try {
            operations.orderPaymentSuccessfulWithoutPayment(order);
        } catch (ShippingAddressNotFoundException | CustomerNotSavedException e) {
            e.printStackTrace();
            return OperationResult.error("Failed to create customer at ZOHO.");
        }
        return OperationResult.ok(Boolean.TRUE);
    }

    @PermitAll
    public SalesOrder getOrderByPaymentRequestId(String orderId) {
        return service.findByPaymentOrderId(orderId);
    }

    @PermitAll
    public void paymentFailed(SalesOrder order, String reason) {
        operations.orderPaymentFailed(order.getPaymentInfo().getOrderId(), reason);
    }

    @PermitAll
    public void revertOrder(SalesOrder order, String reason) {
        operations.revertOrder(order.getId(), reason);
    }

    @Nonnull
    public OperationResult<SalesOrder> placeExchangeOrder(@Nonnull Long originalId, @Nonnull Long shippingAddressId,
                                                          List<ExchangeCartItem> exchangeCartItems, Double customerTotal) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return OperationResult.error("Not logged in");
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return OperationResult.error("Not logged in as customer");
        }

        SalesOrder originalOrder = service.findById(originalId).orElse(null);
        if (Objects.isNull(originalOrder)) {
            return OperationResult.error("Original order not found");
        }

        if (originalOrder.getOrderStatus() == SalesOrderStatus.SHIPPED
                || originalOrder.getOrderStatus() == SalesOrderStatus.DELIVERED) {
            if (CollectionUtils.isNotEmpty(exchangeCartItems)) {
                PostalAddress shippingAddress = postalAddressRepository.findById(shippingAddressId)
                        .orElse(null);
                if (Objects.nonNull(shippingAddress)) {
                    SalesOrder placedOrder = createExchangeSalesOrder(originalOrder, exchangeCartItems,
                            shippingAddress, customerTotal);
                    return OperationResult.ok(placedOrder);
                }

                return OperationResult.error("No address selected");
            } else {
                return OperationResult.error("No items in cart");
            }
        }

        return OperationResult.error("Order is not shipped yet");
    }

    private SalesOrder createExchangeSalesOrder(SalesOrder originalOrder, List<ExchangeCartItem> exchangeCartItems,
                                                PostalAddress shippingAddress, Double customerTotal) {
        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setIsExchangeOrder(true);
        order.setWarehouse(originalOrder.getWarehouse());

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
        operations.orderPlaced(save.getId(), true, customerTotal);

        SalesExchangeReturn salesReturn = new SalesExchangeReturn();
        salesReturn.setForOrder(originalOrder);
        salesReturn.setPlacedOrder(save);
        salesReturn.setOrderDate(LocalDate.now());
        salesReturn.setItems(salesReturnItems);
        salesReturn.setApprovalStatus(ApprovalStatus.NEWLY_CREATED);

        salesReturn = salesReturnService.save(salesReturn);
        if (Objects.nonNull(salesReturn)) {
            AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
            originalOrder.getLogEntries()
                    .add(new LogEntry("Order exchange initiated, exchage order no is " + save.getOrderNo(),
                            currentAppUser.getId(),
                            currentAppUser.getUsername(),
                            currentAppUser.getName()));
            service.save(originalOrder);
        }

        return save;
    }

    @PermitAll
    public boolean isOrderExchanged(Long orderId) {
        SalesExchangeReturn salesReturn = this.salesReturnService.findByPlacedOrderId(orderId,
                ApprovalStatus.getActiveCompatibleStatus());
        return Objects.isNull(salesReturn);
    }

}
