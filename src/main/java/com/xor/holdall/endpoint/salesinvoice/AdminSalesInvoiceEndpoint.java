package com.xor.holdall.endpoint.salesinvoice;

import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesinvoice.*;
import com.xor.holdall.data.model.salesinvoice.exchange.SalesInvoiceExchangeItem;
import com.xor.holdall.data.model.salesorder.SOShippingDetails;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.loyaltypoint.LoyaltyPointTransactionType;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.postal.PostalAddressRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentApplyRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesinvoice.SalesInvoiceService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.data.service.user.customer.loyaltypoints.LoyaltyPointsTransactionService;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Pageable;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Endpoint
@PermitAll
public class AdminSalesInvoiceEndpoint extends AbstractEntityFilterableCrudEndpoint<SalesInvoice, String> {

    private final SalesInvoiceService invoiceService;

    private final CustomerPaymentService customerPaymentService;

    private final CustomerPaymentApplyRepository customerPaymentApplyRepository;

    private final WarehouseRepository warehouseRepository;

    private final WarehouseTransactionService transactionService;
    private final LoyaltyPointsTransactionService loyaltyPointsTransactionService;

    private final CustomerRepository customerRepository;

    private final PostalAddressRepository postalAddressRepository;

    public AdminSalesInvoiceEndpoint(SalesInvoiceService invoiceService,
                                     CustomerPaymentService customerPaymentService,
                                     CustomerPaymentApplyRepository customerPaymentApplyRepository,
                                     WarehouseRepository warehouseRepository,
                                     WarehouseTransactionService transactionService,
                                     LoyaltyPointsTransactionService loyaltyPointsTransactionService,
                                     CustomerRepository customerRepository,
                                     PostalAddressRepository postalAddressRepository) {
        this.invoiceService = invoiceService;
        this.customerPaymentService = customerPaymentService;
        this.customerPaymentApplyRepository = customerPaymentApplyRepository;
        this.warehouseRepository = warehouseRepository;
        this.transactionService = transactionService;
        this.loyaltyPointsTransactionService = loyaltyPointsTransactionService;
        this.customerRepository = customerRepository;
        this.postalAddressRepository = postalAddressRepository;
    }

    @Override
    protected FilterableCrudService<SalesInvoice, String> getService() {
        return invoiceService;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesInvoice> createDeliverySalesInvoice(@Nonnull List<SalesInvoiceItem> invoiceItems,
                                                                    long customerId,
                                                                    @Nonnull Long shippingAddressId,
                                                                    @Nullable SalesInvoiceVoucher voucherApplied,
                                                                    @Nonnull SOShippingDetails shippingDetails,
                                                                    @Nonnull Double shippingCharges,
                                                                    @Nonnull Double loyaltyPointsDiscount,
                                                                    @Nonnull CustomerPayment paymentDetails,
                                                                    @Nonnull String redInvoiceDetails) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        var customer = customerRepository.findById(customerId).orElse(null);
        if (Objects.isNull(customer)) {
            return OperationResult.error("Invalid customer");
        }

        if (CollectionUtils.isNotEmpty(invoiceItems)) {
            PostalAddress shippingAddress = postalAddressRepository.findById(shippingAddressId)
                    .orElse(null);
            SalesInvoice salesInvoice = createDeliverySalesInvoice(warehouse, customer,
                    paymentDetails, invoiceItems, voucherApplied, shippingAddress, shippingDetails,
                    shippingCharges, loyaltyPointsDiscount, redInvoiceDetails);
            return OperationResult.ok(salesInvoice);
        } else {
            return OperationResult.error("Please add items to invoice");
        }
    }

    private SalesInvoice createDeliverySalesInvoice(Warehouse warehouse, Customer customer,
                                                    CustomerPayment paymentDetails,
                                                    List<SalesInvoiceItem> invoiceItems,
                                                    SalesInvoiceVoucher voucherApplied,
                                                    PostalAddress shippingAddress,
                                                    SOShippingDetails shippingDetails,
                                                    Double shippingCharges,
                                                    Double loyaltyPointsApplied,
                                                    String redInvoiceDetails) {
        Objects.requireNonNull(warehouse);
        SalesInvoice invoice = new SalesInvoice();
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setShippingAddress(shippingAddress);
        invoice.setBillingAddress(shippingAddress);
        invoice.setWarehouse(warehouse);
        invoice.setInvoiceType(SalesInvoiceType.COUNTER_DELIVERY);
        invoice.setVoucherApplied(voucherApplied);
        invoice.setCustomer(customer);
        if (Objects.isNull(shippingCharges)) {
            shippingCharges = 0D;
        }
        invoice.setTotalShipping(shippingCharges);
        invoice.setShippingDetails(shippingDetails);
        invoice.setLoyaltyPointsApplied(loyaltyPointsApplied);
        invoice.setItems(new HashSet<>(invoiceItems));

        redInvoiceDetails = Objects.isNull(redInvoiceDetails) ? "" : redInvoiceDetails;
        invoice.setRedInvoiceDetails(redInvoiceDetails);

        var savedInvoice = invoiceService.save(invoice);
        loyaltyPointsTransactionService.saveTransactionForInvoiceRedemption(savedInvoice);

        paymentDetails.setCustomer(customer);
        var savedPaymentDetails = customerPaymentService.save(paymentDetails);

        var paymentApply = new CustomerPaymentApply();
        paymentApply.setOnInvoice(savedInvoice);
        paymentApply.setOrderNo(invoice.getInvoiceNo());
        paymentApply.setAmountApplied(paymentDetails.getAmount());
        paymentApply.setPayment(savedPaymentDetails);
        paymentApply = customerPaymentApplyRepository.save(paymentApply);
        transactionService.saveTransactionFor(paymentApply, WarehouseTransactionChannel.OFFLINE_INVOICE);
        loyaltyPointsTransactionService.saveTransactionFor(paymentApply);
        return savedInvoice;
    }


    private SalesInvoice updateDeliverySalesInvoice(SalesInvoice invoice,
                                                    SalesInvoiceVoucher voucherApplied,
                                                    PostalAddress shippingAddress,
                                                    SOShippingDetails shippingDetails,
                                                    Double shippingCharges) {
        if (Objects.isNull(shippingCharges)) {
            shippingCharges = 0D;
        }

        invoice.setShippingAddress(shippingAddress);
        invoice.setBillingAddress(shippingAddress);
        invoice.setInvoiceType(SalesInvoiceType.COUNTER_DELIVERY);
        invoice.setVoucherApplied(voucherApplied);
        invoice.setTotalShipping(shippingCharges);
        invoice.setShippingDetails(shippingDetails);
        return invoiceService.save(invoice);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public OperationResult<SalesInvoice> createCounterSalesInvoice(@Nonnull List<SalesInvoiceItem> invoiceItems,
                                                                   long customerId,
                                                                   @Nullable SalesInvoiceVoucher voucherApplied,
                                                                   @Nonnull CustomerPayment paymentDetails) {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        var customer = customerRepository.findById(customerId).orElse(null);
        if (Objects.isNull(customer)) {
            return OperationResult.error("Invalid customer");
        }

        if (CollectionUtils.isNotEmpty(invoiceItems)) {
            SalesInvoice salesInvoice = createCounterSalesInvoice(warehouse, customer,
                    invoiceItems, voucherApplied, paymentDetails);
            return OperationResult.ok(salesInvoice);
        } else {
            return OperationResult.error("Please add items to invoice");
        }
    }

    private SalesInvoice createCounterSalesInvoice(Warehouse warehouse, Customer customer,
                                                   List<SalesInvoiceItem> invoiceItems, SalesInvoiceVoucher voucherApplied,
                                                   CustomerPayment paymentDetails) {
        SalesInvoice invoice = new SalesInvoice();
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setBillingAddress(customer.getBillingAddress());
        invoice.setShippingAddress(customer.getBillingAddress());
        invoice.setWarehouse(warehouse);
        invoice.setInvoiceType(SalesInvoiceType.COUNTER_SELL);
        invoice.setVoucherApplied(voucherApplied);
        invoice.setCustomer(customer);
        invoice.setTotalShipping(0d);
        invoice.setItems(new HashSet<>(invoiceItems));

        var savedInvoice = invoiceService.save(invoice);

        paymentDetails.setCustomer(customer);
        var savedPaymentDetails = customerPaymentService.save(paymentDetails);

        var paymentApply = new CustomerPaymentApply();
        paymentApply.setOnInvoice(savedInvoice);
        paymentApply.setOrderNo(invoice.getInvoiceNo());
        paymentApply.setAmountApplied(paymentDetails.getAmount());
        paymentApply.setPayment(savedPaymentDetails);
        paymentApply = customerPaymentApplyRepository.save(paymentApply);
        transactionService.saveTransactionFor(paymentApply, WarehouseTransactionChannel.OFFLINE_INVOICE);
        loyaltyPointsTransactionService.saveTransactionFor(paymentApply);
        return savedInvoice;
    }

    public @Nonnull List<@Nonnull SalesInvoiceMinimalData> listPageableMinData(@Nonnull String filter,
                                                                               Pageable pageable) {
        return EComAppUtils.convertSalesInvoiceToMinData(super.listPageable(filter, pageable));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean cancelInvoice(long invoiceId) {
        var deleted = invoiceService.deleteInvoice(invoiceId);
        return Objects.nonNull(deleted);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean refundInvoice(long invoiceId, @Nonnull List<@Nonnull SalesInvoiceItem> refundItems,
                                 double amountToRefund, @Nonnull PaymentMethod refundMode, double cashPaidToCustomer,
                                 double cashReturned, @Nonnull SalesReturnReason returnReason) {
        var refunded = invoiceService.refundInvoice(invoiceId, refundItems, amountToRefund, refundMode, cashPaidToCustomer, cashReturned, returnReason);
        return Objects.nonNull(refunded);
    }

    public boolean emailInvoiceToCustomer(long invoiceId) {
        return false;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean exchangeInvoice(long originalInvoiceId, @Nonnull List<@Nonnull SalesInvoiceExchangeItem> exchangeItems,
                                   double amountPaid, double amountToRefund, @Nullable PaymentMethod paymentMethod, double cashPaid,
                                   double cashReturned, SalesReturnReason refundReason) {
        var refunded = invoiceService.exchangeInvoice(originalInvoiceId, exchangeItems, amountPaid, amountToRefund, paymentMethod, cashPaid, cashReturned, refundReason);
        return Objects.nonNull(refunded);
    }


    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public List<@Nonnull SalesInvoice> getTodayInvoices() {
        return invoiceService.findAnyMatching(GWFilter.betweenLocalDateTimeToday("creationDate"));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public long getTodayInvoicesCount() {
        return invoiceService.countAnyMatching(GWFilter.betweenLocalDateTimeToday("creationDate"));
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER, SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public double getTodayVoucherDiscountAmount() {
        List<SalesInvoice> todayInvoices = invoiceService.findAnyMatching(GWFilter.betweenLocalDateTimeToday("creationDate"));
        double totalAmount = 0;
        for (SalesInvoice invoice : todayInvoices) {
            totalAmount += invoice.getTotalDiscount();
        }

        return totalAmount;
    }

    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER,
            SystemUserDefaultRoles.STR_ROLE_STORE_EMPLOYEE})
    public double getLoyaltyPointsAppliedToday() {
        List<SalesInvoice> todayInvoices = invoiceService.findAnyMatching(GWFilter.betweenLocalDateTimeToday("creationDate"));
        double totalLoyaltyAmount = 0;
        for (SalesInvoice invoice : todayInvoices) {
            totalLoyaltyAmount += invoice.getLoyaltyPointsApplied();
        }

        return totalLoyaltyAmount;
    }
}
