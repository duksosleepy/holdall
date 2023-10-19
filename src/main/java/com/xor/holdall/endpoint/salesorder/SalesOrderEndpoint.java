package com.xor.holdall.endpoint.salesorder;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.utils.GWConstants;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.saleexchange.ExchangeCartItem;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturnItem;
import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderMinimalData;
import com.xor.holdall.data.model.settings.FundiinPaymentGateway;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.settings.VNPayPaymentGateway;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.customer.CustomerCartRepo;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
import com.xor.holdall.data.repository.settings.FundiinPaymentMethodRepository;
import com.xor.holdall.data.repository.settings.PaymentMethodRepository;
import com.xor.holdall.data.repository.settings.VNPayPaymentMethodRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesexchange.SalesExchangeReturnService;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.restdataoperations.fundiin.FundiinRestDataOperations;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentReqResponse;
import com.xor.holdall.restdataoperations.fundiin.model.FundiinPaymentRequest;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.PaymentGatewayUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.*;

@Endpoint
@PermitAll
public class SalesOrderEndpoint implements HasLogger {
    private final SalesOrderService service;
    private final SalesOrderOperations operations;
    private final SalesExchangeReturnService salesReturnService;

    private final WarehouseRepository warehouseRepository;
    private final CustomerCartRepo cartRepo;
    private final PostalAddressRepository postalAddressRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;
    private final PaymentMethodRepository paymentMethodRepository;
    private final VNPayPaymentMethodRepository vnPayPaymentMethodRepository;
    private final FundiinPaymentMethodRepository fundiinPaymentMethodRepository;

    @Autowired
    public SalesOrderEndpoint(SalesOrderService service, SalesOrderOperations operations,
                              SalesExchangeReturnService salesReturnService, WarehouseRepository warehouseRepository,
                              CustomerCartRepo cartRepo, PostalAddressRepository postalAddressRepository,
                              CustomerRepository customerRepository,
                              CustomerService customerService, PaymentMethodRepository paymentMethodRepository,
                              VNPayPaymentMethodRepository vnPayPaymentMethodRepository,
                              FundiinPaymentMethodRepository fundiinPaymentMethodRepository) {
        this.service = service;
        this.operations = operations;
        this.salesReturnService = salesReturnService;
        this.warehouseRepository = warehouseRepository;
        this.cartRepo = cartRepo;
        this.postalAddressRepository = postalAddressRepository;
        this.customerRepository = customerRepository;
        this.customerService = customerService;
        this.paymentMethodRepository = paymentMethodRepository;
        this.vnPayPaymentMethodRepository = vnPayPaymentMethodRepository;
        this.fundiinPaymentMethodRepository = fundiinPaymentMethodRepository;
    }

    @AnonymousAllowed
    public void testGateway() {
        SalesOrder order = service.findById(984L).orElse(null);
        List<FundiinPaymentGateway> fundiinPaymentGateways = CommonUtils.iterableToList(fundiinPaymentMethodRepository.findAll());
        if (CollectionUtils.isEmpty(fundiinPaymentGateways)) {
            logError("Payment gateway not found");
            return;
        }

        var fundiinPaymentGateway = fundiinPaymentGateways.stream().findFirst().orElse(null);
        if (Objects.isNull(fundiinPaymentGateway)) {
            logError("Payment gateway not found");
            return;
        }

        if (Objects.nonNull(order)) {
            OperationResult<SalesOrder> result = createPaymentGatewayURL(order.getTotalAmount(), "en", order, fundiinPaymentGateway);
            if (result.isOk()) {
                String url = result.getResultData().getPaymentInfo().getPaymentURL();
                System.out.println(url);
            }
        }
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
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public List<@Nonnull SalesOrder> getOrdersByCustomer(@Nonnull List<@Nonnull SalesOrderStatus> status,
                                                         @Nonnull Long customerId) {
        return service.getOrdersByCustomer(customerId, status);
    }

    @Nonnull
    public OperationResult<SalesOrder> placeOrderForCurrentCart(@Nonnull Long shippingAddressId,
                                                                long warehouseId, @Nonnull PaymentMethod paymentMethod,
                                                                @Nonnull String couponApplied,
                                                                SalesOrderShippingMethod shippingMethod,
                                                                SalesOrderDeliveryType deliveryType,
                                                                double shippingCharges,
                                                                String deliveryNotes,
                                                                String redInvoiceDetails,
                                                                double loyaltyPointsRedeemed) {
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

                PostalAddress shippingAddress = null;
                if (Objects.nonNull(shippingAddressId)) {
                    shippingAddress = postalAddressRepository.findById(shippingAddressId)
                            .orElse(null);
                }

                if (shippingMethod.equals(SalesOrderShippingMethod.DELIVER_TO_ADDRESS) && Objects.isNull(shippingAddress)) {
                    return OperationResult.error("Selected address not found");
                }

                SalesOrder placedOrder = createSalesOrder(null, warehouse, items, shippingAddress, paymentMethod,
                        couponApplied, shippingMethod, deliveryType, shippingCharges, deliveryNotes, redInvoiceDetails, loyaltyPointsRedeemed);
                return OperationResult.ok(placedOrder);
            } else {
                return OperationResult.error("No items in cart");
            }
        } else {
            return OperationResult.error("Cart not found");
        }
    }


    @Nonnull
    @AnonymousAllowed
    public OperationResult<SalesOrder> placeOrderGuest(@Nonnull Customer customer,
                                                       Set<@Nonnull CartItem> cartItems,
                                                       long warehouseId,
                                                       @Nonnull PaymentMethod paymentMethod,
                                                       @Nonnull String couponApplied,
                                                       SalesOrderShippingMethod shippingMethod,
                                                       SalesOrderDeliveryType deliveryType,
                                                       double shippingCharges,
                                                       String deliveryNotes,
                                                       String redInvoiceDetails) {

        Warehouse warehouse = EComAppUtils.getWarehouseByIdSafe(warehouseRepository, warehouseId);
        if (Objects.isNull(warehouse)) {
            return OperationResult.error("Please select warehouse");
        }

        if (CollectionUtils.isEmpty(cartItems)) {
            return OperationResult.error("Please add items to cart");
        }

        Customer savedCustomer = null;
        PostalAddress customerShippingAddress = null;

        savedCustomer = customerService.findByUsername(customer.getEmail());
        if (Objects.isNull(savedCustomer)) {
            savedCustomer = customerService.findByMobileNo(customer.getMobileNo());
        }

        if (Objects.isNull(savedCustomer)) {
            savedCustomer = customerService.save(customer);
            customerShippingAddress = savedCustomer.getShippingAddresses().stream().findFirst().orElse(null);
        } else {
            PostalAddress newAddress = savedCustomer.getBillingAddress();
            if (CollectionUtils.isEmpty(savedCustomer.getShippingAddresses())) {
                savedCustomer.setShippingAddresses(new HashSet<>());
            }

            savedCustomer.getShippingAddresses().add(newAddress);
            savedCustomer = customerService.save(savedCustomer);
            if (Objects.nonNull(savedCustomer)) {
                Set<PostalAddress> updatedAddresses = savedCustomer.getShippingAddresses();
                for (PostalAddress address : updatedAddresses) {
                    if (address.compareTo(newAddress) == 0) {
                        customerShippingAddress = address;
                    }
                }
            }
        }

        SalesOrder placedOrder = createSalesOrder(savedCustomer, warehouse, cartItems, customerShippingAddress, paymentMethod,
                couponApplied, shippingMethod, deliveryType, shippingCharges,
                deliveryNotes, redInvoiceDetails, 0);

        return OperationResult.ok(placedOrder);
    }

    private SalesOrder createSalesOrder(Customer customer, Warehouse warehouse, Set<CartItem> items,
                                        PostalAddress shippingAddress, PaymentMethod paymentMethod,
                                        String couponApplied, SalesOrderShippingMethod shippingMethod, SalesOrderDeliveryType deliveryType,
                                        double shippingCharges,
                                        String deliveryNotes, String redInvoiceDetails, double loyaltyPointsRedeemed) {
        Objects.requireNonNull(warehouse);

        SalesOrder order = new SalesOrder();
        if (Objects.nonNull(customer)) {
            order.setCustomer(customer);
        }

        order.setOrderDate(LocalDate.now());
        order.setShippingAddress(shippingAddress);
        order.setWarehouse(warehouse);
        order.setOrderType(SalesOrderType.ONLINE_ORDER);
        order.setCouponApplied(couponApplied);
        order.setShippingMethod(shippingMethod);
        order.setTotalShipping(shippingCharges);
        order.setDeliveryType(deliveryType);
        order.setLoyaltyPointsApplied(loyaltyPointsRedeemed);

        Set<SalesOrderItem> soItems = new HashSet<>();
        var singleItemPoints = loyaltyPointsRedeemed / items.size();
        items.forEach(item -> {
            SalesOrderItem soItem = new SalesOrderItem();
            soItem.setProduct(item.getProduct());
            soItem.setVariation(item.getVariation());
            soItem.setPurchasedProduct(Objects.nonNull(item.getVariation()) ? item.getVariation() : item.getProduct());
            soItem.setQuantity(item.getQuantity());
            soItem.setDiscount(item.getDiscount());
            soItem.setCouponCodeApplied(item.getCouponCodeApplied());
            soItem.setLoyaltyPointsDiscount(singleItemPoints);

            Product prod = Objects.isNull(item.getVariation()) ? item.getProduct() : item.getVariation();
            soItem.setPrice(prod.getPrice().getPrice());
            soItem.setTax(prod.getPrice().getTaxClass().getTax());
            soItems.add(soItem);
        });

        order.setItems(soItems);

        var paymentInfo = order.getPaymentInfo();
        if (Objects.isNull(paymentInfo)) {
            paymentInfo = new PaymentInformation();
        }

        paymentInfo.setPaymentMethod(paymentMethod);
        order.setPaymentInfo(paymentInfo);

        if (StringUtils.isNotBlank(deliveryNotes)) {
            order.addLogEntry("Delivery Notes By Customer: " + deliveryNotes);
        }

        if (StringUtils.isNotBlank(redInvoiceDetails)) {
            order.addLogEntry("Customer asked for red invoice.");
            order.addLogEntry("Red Invoice Details: " + redInvoiceDetails);
        }

        SalesOrder save = service.save(order);
        operations.orderPlaced(save.getId(), false, 0d);

        return save;
    }

    @AnonymousAllowed
    @Nonnull
    public OperationResult<SalesOrder> createPaymentGatewayURL(@Nonnull Double totalAmount, String locale,
                                                               SalesOrder salesOrder, PaymentMethod paymentMethod) {
        if (!paymentMethod.isPaymentGateway()) {
            return OperationResult.error("Please select valid payment method");
        }

        try {
            if (salesOrder.isExchangeOrder()) {
                totalAmount = salesOrder.getTotalAmount();
            }

            if (paymentMethod.isPaymentGatewayVnPay()) {
                HttpServletRequest request =
                        ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
                String requestAddress = request.getRemoteAddr();
                String ipAddress = "";
                if (GWConstants.DEV_MODE_ENABLED) {
                    ipAddress = "106.214.16.39";
                } else {
                    ipAddress = requestAddress;
                }

                VNPayPaymentGateway vnPayGateway = EComAppUtils.getVnPayGateway(vnPayPaymentMethodRepository);
                String paymentGatewayVNPayURL = vnPayGateway.createURL(salesOrder, totalAmount, locale, ipAddress);
                salesOrder.getPaymentInfo().setPaymentURL(paymentGatewayVNPayURL);
                salesOrder.getPaymentInfo().setPaymentMethod(vnPayGateway);
                SalesOrder result = service.save(salesOrder);
                return OperationResult.ok(result);
            } else if (paymentMethod.isPaymentGatewayFundiin()) {
                FundiinPaymentGateway fundiinPaymentGateway = EComAppUtils.getFundiinPayGateway(fundiinPaymentMethodRepository);
                FundiinRestDataOperations fundiinClient = fundiinPaymentGateway.createClient();

                FundiinPaymentRequest fundiinPaymentRequest = PaymentGatewayUtils.createRequestForOrder(salesOrder, totalAmount, fundiinPaymentGateway.getMerchantId());
                FundiinPaymentReqResponse response = fundiinClient.createPaymentRequest(fundiinPaymentRequest);
                salesOrder.getPaymentInfo().setPaymentURL(response.getPaymentURL());
                salesOrder.getPaymentInfo().setPaymentMethod(fundiinPaymentGateway);
                SalesOrder result = service.save(salesOrder);
                return OperationResult.ok(result);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return OperationResult.error(e.getMessage());
        }

        return OperationResult.error("Please select valid payment method");
    }

    @PermitAll
    public void hardDeleteOrder(Long orderId) {
        service.findById(orderId).ifPresent(service::performHardDelete);
    }

    @PermitAll
    public SalesOrder getOrderByPaymentRequestId(String orderId) {
        return service.findByPaymentOrderId(orderId);
    }

    @AnonymousAllowed
    public OperationResult<SalesOrder> orderPaymentSuccessVNPay(VNPayPaymentDetails vnPayPaymentDetails) {
        String orderNo = vnPayPaymentDetails.getVnpTxnRef();
        return operations.processPaymentVNPAY(orderNo, vnPayPaymentDetails, true);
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

    @Nonnull
    @AnonymousAllowed
    public OperationResult<SalesOrderMinimalData> findOrderTrackingInfo(String orderNo) {
        SalesOrder foundOrder = service.findByOrderNo(orderNo);
        if (Objects.isNull(foundOrder)) {
            return OperationResult.error("Unable to find order no");
        }

        return OperationResult.ok(EComAppUtils.convertSalesOrderToMinData(foundOrder));
    }

    @Nonnull
    @AnonymousAllowed
    public Set<@Nonnull SalesOrderItem> findOrderItems(String orderNo) {
        SalesOrder foundOrder = service.findByOrderNo(orderNo);
        if (Objects.isNull(foundOrder)) {
            return Collections.emptySet();
        }

        return foundOrder.getItems();
    }
}