package com.xor.holdall.data.service.salesorder;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.product.BackOrderDetails;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import com.xor.holdall.data.model.user.customer.company.CompanyAccount;
import com.xor.holdall.data.repository.customer.CartItemRepository;
import com.xor.holdall.data.repository.customer.CustomerCartRepo;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.holdall.data.service.salesorder.creditnote.CreditNoteService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.data.service.salesorder.exchange.SalesReturnService;
import com.xor.holdall.exceptions.OrderMarkedAsPaymentFailedBySystem;
import com.xor.holdall.restdataoperations.exceptions.CustomerNotSavedException;
import com.xor.holdall.restdataoperations.exceptions.ShippingAddressNotFoundException;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentResponse;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoRefundRequest;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.UIInfoMessages;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class SalesOrderOperations implements HasLogger {

    private final AppUserService appUserService;
    private final SalesOrderService soService;
    private final CustomerPaymentService customerPaymentService;
    private final CreditNoteService creditNoteService;
    private final SalesReturnService soReturnService;
    private final ProductService productService;
    private final CustomerCartRepo cartRepo;
    private final CartItemRepository cartItemRepo;
    private final InstamojoRestDataOperations instamojoOperations;

    public SalesOrderOperations(AppUserService appUserService, SalesOrderService soService,
                                CustomerPaymentService customerPaymentService,
                                SalesReturnService soReturnService, CreditNoteService creditNoteService,
                                ProductService productService, CustomerCartRepo cartRepo,
                                CartItemRepository cartItemRepo, InstamojoRestDataOperations instamojoOperations) {
        this.appUserService = appUserService;
        this.soService = soService;
        this.customerPaymentService = customerPaymentService;
        this.soReturnService = soReturnService;
        this.creditNoteService = creditNoteService;
        this.productService = productService;
        this.cartRepo = cartRepo;
        this.cartItemRepo = cartItemRepo;
        this.instamojoOperations = instamojoOperations;
    }

    synchronized public void orderPlaced(long orderId, boolean isExchangeOrder, Double customerTotal) {
        var order = soService.findById(orderId).orElse(null);

        if (order == null) {
            return;
        }

        if (order.getBackorderStatus() == SalesOrderBackorderStatus.BACK_ORDER) {
            Set<SalesOrderItem> items = order.getItems();
            for (SalesOrderItem salesOrderItem : items) {
                boolean removed = false;
                Product product = salesOrderItem.getVariation() != null ? salesOrderItem.getVariation()
                        : salesOrderItem.getProduct();
                if (salesOrderItem.getQuantity() > product.getAvailableStock()) {
                    BackOrderDetails backOrderDetails = product.getBackOrderDetails();
                    if (!backOrderDetails.getAllowAllUsers()) {
                        Set<AppUser> allowedList = backOrderDetails.getBackOrderAllowedList();
                        if (allowedList.contains(order.getCustomer())) {
                            allowedList.remove(order.getCustomer());
                            removed = true;
                        }
                    }
                }

                if (removed) {
                    AppUser updatedBy = appUserService.findById(product.getBackOrderDetails().getUpdatedBy())
                            .orElse(null);

                    if (CollectionUtils.isEmpty(product.getBackOrderDetails().getBackOrderAllowedList())) {
                        if (!product.getBackOrderDetails().getAllowAllUsers()) {
                            product.getBackOrderDetails().setAllowBackOrders(false);
                        }
                    }

                    if (Objects.nonNull(updatedBy)) {
                        order.getLogEntries()
                                .add(new LogEntry(
                                        "Backorder for " + product.getSku() + " initiated by " + updatedBy.getName(),
                                        updatedBy.getId(), updatedBy.getUsername(),
                                        updatedBy.getName()));
                    }

                    productService.save(product);
                }
            }
        }

        order.setOrderStatus(SalesOrderStatus.PENDING_PAYMNET);
        if (isExchangeOrder && customerTotal <= AppConstants.MIN_EXCHANGE_AMOUNT_PAYMNET_THRESHOLD) {
            order.setOrderStatus(SalesOrderStatus.PENDING_FOR_APPROVAL);
        }
        SalesOrder updatedOrder = soService.save(order);
        productService.orderPlaced(updatedOrder);

        if (!isExchangeOrder) {
            CustomerCart customerCart = cartRepo.findByCustomerId(updatedOrder.getCustomer().getId());
            if (customerCart != null) {
                Set<CartItem> cartItems = customerCart.getItems();
                for (CartItem cartItem : cartItems) {
                    cartItemRepo.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
                    cartItemRepo.deleteById(cartItem.getId());
                    cartItemRepo.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
                }

                customerCart.getItems().clear();
                cartRepo.save(customerCart);
            }
        }
    }

    synchronized public void orderPaymentSuccessfulWithoutPayment(SalesOrder salesOrder)
            throws ShippingAddressNotFoundException, CustomerNotSavedException {
        var order = soService.findById(salesOrder.getId()).orElse(null);
        Objects.requireNonNull(order);

        if (order.getOrderStatus() == SalesOrderStatus.PAYMENT_SUCCESS
                || order.getOrderStatus() == SalesOrderStatus.PROCESSING) {
            return;
        }

        order.setOrderStatus(SalesOrderStatus.PAYMENT_SUCCESS);
        order = soService.save(order);
        productService.orderPaymentSuccess(order);
    }

    synchronized public void approveExchageOrderPayment(SalesOrder salesOrder)
            throws ShippingAddressNotFoundException, CustomerNotSavedException {
        if (salesOrder.isExchangeOrder()) {
            var order = soService.findById(salesOrder.getId()).orElse(null);
            Objects.requireNonNull(order);

            if (order.getOrderStatus() == SalesOrderStatus.PAYMENT_SUCCESS
                    || order.getOrderStatus() == SalesOrderStatus.PROCESSING) {
                return;
            }

            order.setOrderStatus(SalesOrderStatus.PAYMENT_SUCCESS);
            order = soService.save(order);
            productService.orderPaymentSuccess(order);

            var salesReturn = soReturnService.findByPlacedOrderId(order.getId(), ApprovalStatus.asList());
            salesReturn.setApprovalStatus(ApprovalStatus.APPROVED);
            soReturnService.save(salesReturn);

            SalesOrder originalOrder = salesReturn.getForOrder();
            originalOrder.addLogEntry("Exchange approved, exchange order no is "
                    + order.getOrderNo());
            soService.save(originalOrder);
        }
    }

    synchronized public SalesOrder orderPaymentSuccessful(SalesOrder order, CustomerPayment customerPayment)
            throws ShippingAddressNotFoundException, CustomerNotSavedException {
        System.out.println("Processing payment");
        if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.PAYMENT_SUCCESS)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.PROCESSING)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.READY_FOR_DISPATCH)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.SHIPPED)) {
            return null;
        }

        if (order.getCustomer() instanceof CompanyAccount) {
            return null;
        }

        if (Objects.isNull(customerPayment)) {
            return null;
        }

        order.setOrderStatus(SalesOrderStatus.PAYMENT_SUCCESS);
        PaymentInformation paymentInfo = order.getPaymentInfo();
        paymentInfo.setRazorPayPaymentId(customerPayment.getPaymentId());
        paymentInfo.setRazorpaySignature("");
        paymentInfo.setInstrumentType(customerPayment.getInstrumentType());
        paymentInfo.setBillingInstrumentType(customerPayment.getBillingInstrument());
        paymentInfo.setAmountReceived(customerPayment.getAmount());

        order.addLogEntry("Order Payment of Rs." + customerPayment.getAmount() + " received. Payment ID is "
                + customerPayment.getPaymentId());

        CustomerPaymentApply applyPayment = new CustomerPaymentApply();
        applyPayment.setOnOrder(order);
        applyPayment.setOrderNo(order.getOrderNo());
        applyPayment.setPayment(customerPayment);
        applyPayment.setAmountApplied(customerPayment.getAmount());
        customerPaymentService.getCustomerPaymentApplyRepository().save(applyPayment);
        customerPayment = customerPaymentService.save(customerPayment);

        if (order.isExchangeOrder()) {
            var salesReturn = soReturnService.findByPlacedOrderId(order.getId(), ApprovalStatus.asList());
            salesReturn.setApprovalStatus(ApprovalStatus.APPROVED);
            soReturnService.save(salesReturn);

            SalesOrder orignalOrder = salesReturn.getForOrder();
            orignalOrder.getLogEntries()
                    .add(new LogEntry(
                            "Exchange approved, payment received of Rs. " + customerPayment.getAmount()
                                    + " for exchange order "
                                    + order.getOrderNo(),
                            -1l,
                            UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));

            soService.save(orignalOrder);
        }

        order = soService.save(order);
        productService.orderPaymentSuccess(order);
        return order;
    }

    synchronized public void orderPaymentFailed(String paymentOrderId, String reason) {
        if (StringUtils.isBlank(paymentOrderId)) {
            return;
        }

        this.paymentFailed(soService.findByPaymentOrderId(paymentOrderId), reason);
    }

    synchronized public void revertOrder(Long orderId, String reason) {
        var order = soService.findById(orderId).orElse(null);
        Objects.requireNonNull(order);
        this.paymentFailed(order, reason);
    }

    synchronized public SalesOrder cancelOrder(Long orderId, String reason) {
        var order = soService.findById(orderId).orElse(null);
        Objects.requireNonNull(order);
        return this.orderCancelled(order, reason);
    }

    synchronized public SalesOrder cancelOrderFromProcessing(Long orderId, String reason) {
        var order = soService.findById(orderId).orElse(null);
        Objects.requireNonNull(order);
        return this.orderCancelledFromProcessing(order, reason);
    }

    synchronized public SalesOrder orderCancelledFromProcessing(SalesOrder order, String reason) {
        Objects.requireNonNull(order);

        order.setFailMarkBySystem(true);
        order.setOrderStatus(SalesOrderStatus.CANCELLED);
        PaymentInformation paymentInfo = order.getPaymentInfo();
        paymentInfo.setReason(reason);

        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        order.getLogEntries()
                .add(new LogEntry("Order cancelled by " + currentAppUser.getName(), currentAppUser.getId(),
                        currentAppUser.getUsername(),
                        currentAppUser.getName()));
        order = soService.save(order);
        productService.orderCancelledFromProcessing(order);

        for (CustomerPaymentApply orderPayments : order.getOrderPayments()) {
            // TODO create refund and refund amount applied
        }

        if (order.isExchangeOrder()) {
            var salesReturn = soReturnService.findByPlacedOrderId(order.getId(),
                    Arrays.asList(ApprovalStatus.NEWLY_CREATED));
            salesReturn.setApprovalStatus(ApprovalStatus.REJECTED);
            soReturnService.save(salesReturn);

            SalesOrder orignalOrder = salesReturn.getForOrder();
            orignalOrder.getLogEntries()
                    .add(new LogEntry(
                            "Exchange canclled, exchange order no "
                                    + order.getOrderNo() + " was cancelled.",
                            -1l,
                            UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));

            soService.save(orignalOrder);
        }

        return order;
    }

    synchronized public SalesOrder orderCancelled(SalesOrder order, String reason) {
        Objects.requireNonNull(order);

        if (!(order.getCustomer() instanceof CompanyAccount)) {
            order.setFailMarkBySystem(true);
            order.setOrderStatus(SalesOrderStatus.CANCELLED);
            PaymentInformation paymentInfo = order.getPaymentInfo();
            paymentInfo.setReason(reason);
            order.getLogEntries()
                    .add(new LogEntry("Order cancelled by " + UIInfoMessages.ORDER_LOG_AUTO_USER_NAME, -1l,
                            UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));
            order = soService.save(order);
            productService.orderReverted(order);

            if (order.isExchangeOrder()) {
                var salesReturn = soReturnService.findByPlacedOrderId(order.getId(),
                        Arrays.asList(ApprovalStatus.NEWLY_CREATED));
                salesReturn.setApprovalStatus(ApprovalStatus.REJECTED);
                soReturnService.save(salesReturn);

                SalesOrder orignalOrder = salesReturn.getForOrder();
                orignalOrder.getLogEntries()
                        .add(new LogEntry(
                                "Exchange canclled, exchange order no "
                                        + order.getOrderNo() + " was cancelled.",
                                -1l,
                                UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                                UIInfoMessages.ORDER_LOG_AUTO_NAME));

                soService.save(orignalOrder);
            }
            return order;
        }

        return order;
    }

    synchronized public void paymentFailed(SalesOrder order, String reason) {
        Objects.requireNonNull(order);

        if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.PAYMENT_FAILED)) {
            return;
        }

        if (!(order.getCustomer() instanceof CompanyAccount)) {
            order.setOrderStatus(SalesOrderStatus.PAYMENT_FAILED);
            PaymentInformation paymentInfo = order.getPaymentInfo();
            paymentInfo.setReason(reason);
            order.getLogEntries()
                    .add(new LogEntry("Order Payment failed", -1l, UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                            UIInfoMessages.ORDER_LOG_AUTO_NAME));
            order = soService.save(order);
            productService.orderReverted(order);
        }
    }

    synchronized public void processLatePayment(SalesOrder order) {
        // this.save(order);
    }

    synchronized public OperationResult<SalesOrder> processPayment(SalesOrder salesOrder, String paymentId,
                                                                   boolean ingnoreSystemMarks) {
        var order = soService.findById(salesOrder.getId()).orElse(null);
        if (Objects.isNull(order)) {
            return OperationResult.error("Invalid order");
        }

        InstamojoPaymentResponse paymentDetails = instamojoOperations.getPaymentDetails(paymentId);

        if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.PAYMENT_SUCCESS)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.PROCESSING)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.READY_FOR_DISPATCH)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.SHIPPED)) {

            logInfo("Order was already paid, finding other orders");
            boolean foundOtherOrder = false;
            if (StringUtils.equals(paymentDetails.getBillingInstrument(),
                    InstamojoRestDataOperations.INSTAMOJO_BILLING_INSTRUMENT_BANK_TRANSFER)) {
                List<SalesOrder> otherPendingOrders = soService.getOrdersByCustomer(order.getCustomer().getId(),
                        Arrays.asList(SalesOrderStatus.PENDING_PAYMNET));
                for (SalesOrder sOrder : otherPendingOrders) {
                    logInfo("Checking " + sOrder.getOrderNo());
                    if (Double.compare(paymentDetails.getAmount(), order.getTotalAmount()) == 0) {
                        order = sOrder;
                        logInfo("Amount matched for " + sOrder.getOrderNo());
                        foundOtherOrder = true;
                        break;
                    }
                }
            }

            if (!foundOtherOrder) {
                return OperationResult.error("Order is already " + order.getOrderStatus().getDisplayName());
            }
        }

        if (Objects.equals(Boolean.TRUE, paymentDetails.getStatus())) {
            if (!ingnoreSystemMarks && (order.getOrderStatus() == SalesOrderStatus.PAYMENT_FAILED
                    || order.getOrderStatus() == SalesOrderStatus.CANCELLED) && order.getFailMarkBySystem()) {
                throw new OrderMarkedAsPaymentFailedBySystem();
            } else {
                logInfo("Marking success " + order.getOrderNo());
                if (order.getOrderStatus() == SalesOrderStatus.PAYMENT_FAILED) {
                    logInfo("Decrementing inventory");
                    productService.orderPlaced(order);
                }

                Double amount = CommonUtils.mathRound(paymentDetails.getAmount());
                Double fees = CommonUtils.mathRound(paymentDetails.getFees());
                Double totalTax = CommonUtils.mathRound(paymentDetails.getTotalTaxes());

                Double finalAmount = amount - fees - totalTax;
                finalAmount = CommonUtils.mathRound(finalAmount);
                if (!order.isExchangeOrder()) {
                    finalAmount = (order.getTotalAmount() > finalAmount) ? order.getTotalAmount()
                            : finalAmount;
                }

                CustomerPayment customerPayment = new CustomerPayment();
                customerPayment.setCustomer(order.getCustomer());
                customerPayment.setPaymentReceviedAt(LocalDateTime.now());
                customerPayment.setPaymentId(paymentDetails.getID());
                customerPayment.setAmount(finalAmount);
                customerPayment.setFees(fees);
                customerPayment.setTotalTaxes(totalTax);
                customerPayment.setInstrumentType(paymentDetails.getInstrumentType());
                customerPayment.setBillingInstrument(paymentDetails.getBillingInstrument());
                customerPayment.setPayoutURL(paymentDetails.getPayout());
                customerPayment.setPaymentMethod(AppConstants.PAYMENT_METHOD_INSTAMOJO);
                customerPayment.setPaymentURL(order.getPaymentInfo().getPaymentURL());
                customerPayment = customerPaymentService.save(customerPayment);

                try {
                    SalesOrder savedOrder = this.orderPaymentSuccessful(order, customerPayment);
                    return OperationResult.ok(savedOrder);
                } catch (ShippingAddressNotFoundException | CustomerNotSavedException e) {
                    // This will not happen
                    e.printStackTrace();
                    return OperationResult.error("Failed to create customer record on zoho");
                }
            }
        } else {
            logInfo("Marking failed");
            paymentFailed(order, "Instamojo reported failed status for this payment");
            return OperationResult.error("Order payment was failed at payment gateway");
        }
    }

    public OperationResult<SalesOrder> markOrderReadyForDispatch(SalesOrder salesOrder) {
        var order = soService.findById(salesOrder.getId()).orElse(null);
        if (Objects.isNull(order)) {
            return OperationResult.error("Invalid order");
        }

        if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.READY_FOR_DISPATCH)
                || !Objects.equals(order.getOrderStatus(), SalesOrderStatus.PROCESSING)
                || Objects.equals(order.getOrderStatus(), SalesOrderStatus.SHIPPED)) {

            logInfo("Order was already dispatched");
        }

        if (order.getOrderStatus() == SalesOrderStatus.PROCESSING
                || order.getOrderStatus() == SalesOrderStatus.ON_HOLD) {
            logInfo("Marking ready for dispatch " + order.getOrderNo());
            order.setOrderStatus(SalesOrderStatus.READY_FOR_DISPATCH);
            order = soService.save(order);

            if (order.isExchangeOrder()) {
                SalesReturn salesReturn = soReturnService.findByPlacedOrderId(order.getId(),
                        ApprovalStatus.getActiveCompatibleStatus());
                salesReturn = soReturnService.save(salesReturn);

                // Create Credit Note
                CreditNote creditNote = new CreditNote(salesReturn);
                creditNote = creditNoteService.save(creditNote);

                // Apply to invoice
                Double amountInvoiced = 0d;
                if (CollectionUtils.isNotEmpty(order.getOrderPayments())) {
                    for (CustomerPaymentApply orderPayments : order.getOrderPayments()) {
                        amountInvoiced += orderPayments.getAmountApplied();
                    }
                }

                Double creditsToApply = order.getTotalAmount() - amountInvoiced;
                creditsToApply = creditsToApply > creditNote.getTotalAmount() ? creditNote.getTotalAmount()
                        : creditsToApply;

                CreditNoteCreditApply creditApply = new CreditNoteCreditApply();
                creditApply.setAppliedOnOrder(order);
                creditApply.setCreditNote(creditNote);
                creditApply.setAmountApplied(creditsToApply);
                creditApply.setOrderNo(order.getOrderNo());
                creditApply = creditNoteService.getCreditApplyRepository().save(creditApply);

                creditNote = creditNoteService.findById(creditNote.getId()).orElse(null);
                Objects.requireNonNull(creditNote); // Will not occur

                Double remainingCredits = creditNoteService.calculateRemainingCredits(creditNote);
                if (remainingCredits > 0) {
                    // Refund remaining amount
                    Double creditsRefunded = 0d;
                    for (CustomerPaymentApply customerPaymentApplied : salesReturn.getForOrder().getOrderPayments()) {
                        if (creditsRefunded >= remainingCredits) {
                            break;
                        }

                        Double amount = remainingCredits > customerPaymentApplied.getAmountApplied()
                                ? customerPaymentApplied.getAmountApplied()
                                : remainingCredits;

                        CreditNoteRefund creditNoteRefund = new CreditNoteRefund();
                        creditNoteRefund.setOnOrder(order);
                        creditNoteRefund.setCreditNote(creditNote);
                        creditNoteRefund.setRefundAmount(amount);
                        creditNoteRefund.setRefundedFrom(customerPaymentApplied.getPayment());
                        creditNoteRefund.setDate(LocalDate.now());
                        creditNoteRefund.setRefundMode(customerPaymentApplied.getPayment().getBillingInstrument());
                        creditNoteRefund.setReferenceNo(order.getOrderNo());
                        creditNoteRefund.setDescription("Refund against exchage order no " + order.getOrderNo()
                                + ", Refunded from " + salesReturn.getForOrder().getOrderNo());

                        try {
                            creditNoteRefund = creditNoteService.getCreditNoteRefundRepository().save(creditNoteRefund);
//                            if (StringUtils.equals(creditNoteRefund.getRefundedFrom().getPaymentMethod(),
//                                    AppConstants.PAYMENT_METHOD_INSTAMOJO)) {
//                                createInstamojoRefund(creditNoteRefund);
//                            } else if (StringUtils.equals(creditNoteRefund.getRefundedFrom().getPaymentMethod(),
//                                    AppConstants.PAYMENT_METHOD_RAZORPAY)) {
//                                initRazorPayPartialRefund(creditNoteRefund);
//                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                        creditsRefunded += amount;
                    }
                }

                String orderNo = salesReturn.getForOrder().getOrderNo();
                SalesOrderStatus orderStatus = salesReturn.getForOrder().getOrderStatus();
                salesReturn.getItems().forEach(soReturnItem -> {
                    Product product = Objects.nonNull(soReturnItem.getSoItem().getVariation())
                            ? soReturnItem.getSoItem().getVariation()
                            : soReturnItem.getSoItem().getProduct();
                    productService.incrementForExchange(product.getId(), soReturnItem.getQuantity(), orderNo,
                            orderStatus);
                });
            }

            return OperationResult.ok(order);
        }

        return OperationResult.error("Order is already dispatched");
    }

    public OperationResult<SalesOrder> markOrderShipped(Long salesOrderId, SOShippingDetails details) {
        var order = soService.findById(salesOrderId).orElse(null);
        if (Objects.isNull(order)) {
            return OperationResult.error("Invalid order");
        }

        if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.SHIPPED)) {
            logInfo("Order was already shipped");
            return OperationResult.error("Order was already shipped");
        }

        if (order.getOrderStatus() == SalesOrderStatus.READY_FOR_DISPATCH) {
            logInfo("Marking shipped  " + order.getOrderNo());
            order.setShippingDetails(details);
            var savedOrder = soService.save(order);
            soService.sendOrderDispatchMail(order);

            return OperationResult.ok(savedOrder);
        }

        return OperationResult.error("Order is already dispatched");
    }

    /******* Refund Related Operations ********/
    synchronized public boolean initiateRefund(Long orderId, List<SalesOrderItem> refundItems,
                                               Double totalRefundAmount, String refundReason) {

        SalesOrder salesOrder = this.soService.findById(orderId).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            Set<SalesOrderItem> items = salesOrder.getItems();
            for (SalesOrderItem salesOrderItem : items) {
                for (SalesOrderItem refundItem : refundItems) {
                    if (salesOrderItem.getId().equals(refundItem.getId())) {
                        salesOrderItem
                                .setNewRefundedQuantity(refundItem.getRefundedQuantity());
                        salesOrderItem.setRefundedQuantity(
                                salesOrderItem.getRefundedQuantity() + refundItem.getRefundedQuantity());
                        salesOrderItem.setRefundReason(refundReason);
                        break;
                    }
                }
            }
        }

        Double finalRefundAmount = salesOrder.getRefundedAmount() + totalRefundAmount;
        if (finalRefundAmount >= (salesOrder.getOrderSubTotal() - salesOrder.getTotalDiscount())) {
            return this.initateCompleteRefund(orderId, refundReason);
        }

        salesOrder.setRefundedAmount(salesOrder.getRefundedAmount() + totalRefundAmount);
        salesOrder.setRefundReson(refundReason);
        salesOrder.setRefundStatus(SalesOrderRefundStatus.PARTIAL_REFUND);

        if (!(salesOrder.getCustomer() instanceof CompanyAccount)) {
            Double amountProcessed = 0d;

            for (CustomerPaymentApply paymentApplied : salesOrder.getOrderPayments()) {
                if (amountProcessed == totalRefundAmount) {
                    break;
                }

                Double refundAmount = (totalRefundAmount > paymentApplied.getAmountApplied())
                        ? paymentApplied.getAmountApplied()
                        : totalRefundAmount;
                CustomerPaymentRefund refund = new CustomerPaymentRefund();
                refund.setOnOrder(salesOrder);
                refund.setRefundAmount(refundAmount);
                refund.setRefundMode(paymentApplied.getPayment().getPaymentMethod());
                refund.setReferenceNo(salesOrder.getOrderNo());
                refund.setDescription(refundReason);
                refund.setPayment(paymentApplied.getPayment());

                refund = customerPaymentService.getCustomerPaymentRefundRepository().save(refund);
                amountProcessed += refundAmount;

                if (Objects.nonNull(refund)) {
                    if (StringUtils.equals(salesOrder.getPaymentInfo().getPaymentMethod(),
                            AppConstants.PAYMENT_METHOD_INSTAMOJO)) {
                        this.createInstamojoRefund(refund);
                    }
                }
            }
        }

        SalesOrder savedOrder = this.processRefund(salesOrder);

        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // mailSenderHelper.sendPartialRefundEmail(savedOrder);
                    // smsSenderHelper.sendPartialRefundSMS(savedOrder);
                }
            }).start();
        } catch (Exception e) {

        }
        return true;

    }

    public boolean initateCompleteRefund(Long orderId, String refundReason) {
        SalesOrder salesOrder = this.soService.findById(orderId).orElse(null);
        if (Objects.nonNull(salesOrder)) {
            Set<SalesOrderItem> items = salesOrder.getItems();
            for (SalesOrderItem salesOrderItem : items) {
                salesOrderItem
                        .setNewRefundedQuantity(salesOrderItem.getQuantity() - salesOrderItem.getRefundedQuantity());
                salesOrderItem.setRefundedQuantity(salesOrderItem.getQuantity());
                salesOrderItem.setRefundReason(refundReason);
            }
        }

        assert salesOrder != null;
        Double totalRefundAmount = salesOrder.getTotalAmount();
        totalRefundAmount -= salesOrder.getRefundedAmount();

        salesOrder.setRefundedAmount(salesOrder.getTotalAmount());
        salesOrder.setRefundReson(refundReason);
        salesOrder.setRefundStatus(SalesOrderRefundStatus.COMPLETE_REFUND);
        salesOrder.setOrderStatus(SalesOrderStatus.CANCELLED);

        try {
            if (!(salesOrder.getCustomer() instanceof CompanyAccount)) {
                for (CustomerPaymentApply paymentApplied : salesOrder.getOrderPayments()) {
                    Double refundAmount = paymentApplied.getAmountApplied();
                    CustomerPaymentRefund refund = new CustomerPaymentRefund();
                    refund.setOnOrder(salesOrder);
                    refund.setRefundAmount(refundAmount);
                    refund.setRefundMode(paymentApplied.getPayment().getPaymentMethod());
                    refund.setReferenceNo(salesOrder.getOrderNo());
                    refund.setDescription(refundReason);
                    refund.setPayment(paymentApplied.getPayment());

                    refund = customerPaymentService.getCustomerPaymentRefundRepository().save(refund);
                    if (Objects.nonNull(refund)) {
                        if (StringUtils.equals(refund.getPayment().getPaymentMethod(),
                                AppConstants.PAYMENT_METHOD_INSTAMOJO)) {
                            this.createInstamojoRefund(refund);
                        }

                    }
                }

            }
        } catch (Exception e) {
            salesOrder.getLogEntries()
                    .add(new LogEntry(
                            "Instamojo refund failed please process refund manually for payment ID "
                                    + salesOrder.getPaymentInfo().getRazorPayPaymentId(),
                            -1L, UIInfoMessages.ORDER_LOG_AUTO_USER_NAME, UIInfoMessages.ORDER_LOG_AUTO_NAME));
        }

        SalesOrder savedOrder = this.processRefund(salesOrder);
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    // mailSenderHelper.sendCompleteRefundEmail(savedOrder);
                    // smsSenderHelper.sendOrderCancelledSMS(savedOrder);
                }
            }).start();
        } catch (Exception ignored) {
        }
        return true;
    }

    private void createInstamojoRefund(CustomerPaymentRefund refund) {
        InstamojoRefundRequest request = new InstamojoRefundRequest();
        request.setBody(refund.getDescription());
        request.setTransactionID("refund_" + Calendar.getInstance().getTimeInMillis());
        request.setRefundAmount(refund.getRefundAmount());
        request.setType("QNR");
        request.setBody("Order no " + refund.getOnOrder().getOrderNo() + ", Payment ID: "
                + refund.getPayment().getPaymentId());
        var response = instamojoOperations.createRefundRequest(request,
                refund.getPayment().getPaymentId());

    }

    private boolean createInstamojoRefund(CreditNoteRefund refund) {
        InstamojoRefundRequest request = new InstamojoRefundRequest();
        request.setBody(refund.getDescription());
        request.setTransactionID("refund_" + Calendar.getInstance().getTimeInMillis());
        request.setRefundAmount(refund.getRefundAmount());
        request.setType("QNR");

        assert refund.getRefundedFrom() != null;
        request.setBody("Order no " + refund.getOnOrder().getOrderNo() + ", Payment ID: "
                + refund.getRefundedFrom().getPaymentId());
        var response = instamojoOperations.createRefundRequest(request,
                refund.getRefundedFrom().getPaymentId());

        return response.getSuccess();
    }

    synchronized public SalesOrder processRefund(SalesOrder order) {
        productService.orderRefunded(order);
        return soService.save(order);
    }
}
