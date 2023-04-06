package com.xor.holdall.endpoint.salesorder;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.exchange.ExchangeCartItem;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturnItem;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerCartRepo;
import com.xor.holdall.data.repository.customer.CustomerShippingAddressRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.exchange.SalesReturnService;
import com.xor.holdall.restdataoperations.exceptions.CustomerNotSavedException;
import com.xor.holdall.restdataoperations.exceptions.ShippingAddressNotFoundException;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentRequest;
import com.xor.holdall.utils.AppConstants;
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
    private final SalesReturnService salesReturnService;
    private final CustomerCartRepo cartRepo;
    private final CustomerShippingAddressRepository shippingAddressRepo;
    private final InstamojoRestDataOperations instamojoClient;

    @Autowired
    public SalesOrderEndpoint(SalesOrderService service, SalesOrderOperations operations,
                              SalesReturnService salesReturnService, CustomerCartRepo cartRepo,
                              final CustomerShippingAddressRepository shippingAddressRepo, InstamojoRestDataOperations instamojoClient) {
        this.service = service;
        this.operations = operations;
        this.salesReturnService = salesReturnService;
        this.cartRepo = cartRepo;
        this.shippingAddressRepo = shippingAddressRepo;
        this.instamojoClient = instamojoClient;
    }

    @Nonnull
    public List<@Nonnull SalesOrder> getOrdersForCurrentUser(List<SalesOrderStatus> status) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (currentAppUser instanceof Customer) {
            return service.getOrdersByCustomer(currentAppUser.getId(), status);
        }

        return Collections.emptyList();
    }

    @Nullable
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_CUSTOMER})
    public SalesOrder getOrderForCurrentUserByOrderId(@Nonnull Long orderId) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (currentAppUser instanceof Customer) {
            var foundOrder = service.findById(orderId).orElse(null);
            if (Objects.equals(currentAppUser.getId(), foundOrder.getCustomer().getId())) {
                return foundOrder;
            }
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
    public OperationResult<SalesOrder> placeOrderForCurrentCart(@Nonnull Long shippingAddressId) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (currentAppUser instanceof Customer) {
            CustomerCart foundCart = cartRepo.findByCustomerId(currentAppUser.getId());
            if (Objects.nonNull(foundCart)) {
                Set<CartItem> items = foundCart.getItems();
                if (CollectionUtils.isNotEmpty(items)) {
                    CustomerShippingAddress shippingAddress = shippingAddressRepo.findById(shippingAddressId)
                            .orElse(null);
                    if (Objects.nonNull(shippingAddress)) {
                        SalesOrder placedOrder = createSalesOrder(items, shippingAddress.getAddress());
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

        return OperationResult.error("Not logged in");
    }

    private SalesOrder createSalesOrder(Set<CartItem> items, PostalAddress shippingAddress) {
        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);

        Set<SalesOrderItem> soItems = new HashSet<>();
        items.forEach(item -> {
            SalesOrderItem soItem = new SalesOrderItem();
            soItem.setProduct(item.getProduct());
            soItem.setVariation(item.getVariation());
            soItem.setQuantity(item.getQuantity());

            Product prod = Objects.isNull(item.getVariation()) ? item.getProduct() : item.getVariation();
            soItem.setPrice(prod.getPrice().getPrice());
            soItem.setTax(prod.getPrice().getTaxClass().getTax());
            soItems.add(soItem);
        });

        order.setItems(soItems);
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
    public OperationResult<SalesOrder> placeExchangeOrder(@Nonnull Long orignalOrerId, @Nonnull Long shippingAddressId,
                                                          List<ExchangeCartItem> exchangeCartItems, Double customerTotal) {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        SalesOrder orignalOrder = service.findById(orignalOrerId).orElse(null);
        if (currentAppUser instanceof Customer) {
            if (Objects.isNull(orignalOrder)) {
                return OperationResult.error("Orignal order not found");
            }

            if (orignalOrder.getOrderStatus() == SalesOrderStatus.SHIPPED
                    || orignalOrder.getOrderStatus() == SalesOrderStatus.DELIVERED) {
                if (CollectionUtils.isNotEmpty(exchangeCartItems)) {
                    CustomerShippingAddress shippingAddress = shippingAddressRepo.findById(shippingAddressId)
                            .orElse(null);
                    if (Objects.nonNull(shippingAddress)) {
                        SalesOrder placedOrder = createExchangeSalesOrder(orignalOrder, exchangeCartItems,
                                shippingAddress.getAddress(), customerTotal);
                        return OperationResult.ok(placedOrder);
                    }

                    return OperationResult.error("No address selected");
                } else {
                    return OperationResult.error("No items in cart");
                }
            }

        }

        return OperationResult.error("Not logged in");
    }

    private SalesOrder createExchangeSalesOrder(SalesOrder orignalOrder, List<ExchangeCartItem> exchangeCartItems,
                                                PostalAddress shippingAddress, Double customerTotal) {
        SalesOrder order = new SalesOrder();
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setIsExchangeOrder(true);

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
        operations.orderPlaced(save.getId(), true, customerTotal);

        SalesReturn salesReturn = new SalesReturn();
        salesReturn.setForOrder(orignalOrder);
        salesReturn.setPlacedOrder(save);
        salesReturn.setOrderDate(LocalDate.now());
        salesReturn.setItems(salesReturnItems);
        salesReturn.setApprovalStatus(ApprovalStatus.NEWLY_CREATED);

        salesReturn = salesReturnService.save(salesReturn);
        if (Objects.nonNull(salesReturn)) {
            AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
            orignalOrder.getLogEntries()
                    .add(new LogEntry("Order exchange initiated, exchage order no is " + save.getOrderNo(),
                            currentAppUser.getId(),
                            currentAppUser.getUsername(),
                            currentAppUser.getName()));
            service.save(orignalOrder);
        }

        return save;
    }

    @PermitAll
    public boolean isOrderExchanged(Long orderId) {
        SalesReturn salesReturn = this.salesReturnService.findByPlacedOrderId(orderId,
                ApprovalStatus.getActiveCompatibleStatus());
        return Objects.isNull(salesReturn);
    }

}
