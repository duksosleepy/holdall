package com.xor.holdall.data.model.salesorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPaymentStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.utils.UIInfoMessages;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "orderNo",
        "customer.name", "customer.mobileNo", "paymentInfo.razorPayPaymentId"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesOrder extends ApprovableEntity {

    @Nullable
    @ManyToOne(fetch = FetchType.EAGER)
    protected AppUser createdBy;

    @Nullable
    protected LocalDateTime creationDate = LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID);

    @Nullable
    @ManyToOne(fetch = FetchType.EAGER)
    protected AppUser lastModifiedBy;

    @Nullable
    @LastModifiedDate
    protected LocalDateTime lastModifiedDate = LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID);

    private String orderNo;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "so_customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @NotEmpty(message = "Please add order items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "order_id")
    private Set<SalesOrderItem> items;

    @NotNull
    @Column(nullable = false)
    private LocalDate orderDate = LocalDate.now();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private PostalAddress billingAddress;

    //    @NotNull
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "shipping_address_id")
    private PostalAddress shippingAddress;

    private SalesOrderShippingMethod shippingMethod;

    private Double orderSubTotal;

    private Double totalShipping;

    private Double totalTax;

    private Double totalDiscount;

    private Double totalAmount;

    @Nullable
    private String couponApplied = "";

    @Nullable
    private String gstNo;

    @Nullable
    @Column(columnDefinition = "text default ''")
    private String redInvoiceDetails;

    private Double invoiceAmount = 0d;

    @Nullable
    private LocalDate invoiceDate = null;

    private String invoiceNumber = "";

    private String invoicePath = "";

    private boolean failMarkBySystem = false;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    private SalesOrderStatus orderStatus = SalesOrderStatus.DRAFT;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    private SalesOrderType orderType = SalesOrderType.ONLINE_ORDER;

    @Nonnull
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private SalesOrderBackorderStatus backorderStatus = SalesOrderBackorderStatus.IN_STOCK_ORDER;

    @Nonnull
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private SalesOrderRefundStatus refundStatus = SalesOrderRefundStatus.NO_REFUND;

    @Nonnull
    @Column(nullable = false, columnDefinition = "bit(1) default 0")
    private boolean isExchangeOrder = false;

    @Nonnull
    @NotNull
    private PaymentInformation paymentInfo = new PaymentInformation();

    @NotNull
    @OneToMany(mappedBy = "onOrder")
    private Set<CustomerPaymentApply> orderPayments = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "appliedOnOrder")
    private Set<CreditNoteCreditApply> orderCreditApplied = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "onOrder")
    private Set<CustomerPaymentRefund> orderPaymentRefunds = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "onOrder")
    private Set<CreditNoteRefund> orderCreditNotesRefunds = new HashSet<>();

    @JsonManagedReference("package_order")
    @NotNull
    @OneToMany(mappedBy = "forOrder")
    private Set<SalesOrderPackage> packages = new HashSet<>();

    @Nonnull
    @OrderBy("creationDate DESC")
    @ElementCollection
    private Set<LogEntry> logEntries = new HashSet<>();

    @Transient
    @Nonnull
    private boolean includeShipping = true;

    @Transient
    @Nonnull
    private SalesOrderPaymentStatus paymentStatus;


    //Report related
    @Transient
    private String subTotalFormatted;

    @Transient
    private String totalDiscountFormatted;

    @Transient
    private String totalTaxFormatted;

    @Transient
    private String totalAmountFormatted;

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public Set<SalesOrderItem> getItems() {
        return this.items;
    }

    public void setItems(Set<SalesOrderItem> items) {
        this.items = items;
    }

    public String getOrderDateFormatted() {
        return FormattingUtils.getFullDate(this.orderDate);
    }

    public LocalDate getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public PostalAddress getShippingAddress() {
        return this.shippingAddress;
    }

    public void setShippingAddress(PostalAddress shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingAddressLines() {
        if (Objects.isNull(getShippingAddress())) {
            return "-";
        }

        return (StringUtils.isNotBlank(this.shippingAddress.getAddressLine1())
                ? (this.shippingAddress.getAddressLine1() + ",")
                : "") +
                (StringUtils.isNotBlank(this.shippingAddress.getAddressLine2())
                        ? (this.shippingAddress.getAddressLine2() + ",")
                        : "") +
                (StringUtils.isNotBlank(this.shippingAddress.getLandmark())
                        ? ("Landmark: " + this.shippingAddress.getLandmark())
                        : "");
    }

    public SalesOrderShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(SalesOrderShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public Double getOrderSubTotal() {
        return this.orderSubTotal;
    }

    public void setOrderSubTotal(Double orderSubTotal) {
        this.orderSubTotal = orderSubTotal;
    }

    public PostalAddress getBillingAddress() {
        return this.billingAddress;
    }

    public void setBillingAddress(PostalAddress billingAddress) {
        this.billingAddress = billingAddress;
    }

    public String getBillingAddressSafe() {
        return Objects.nonNull(this.billingAddress) ? this.billingAddress.toString() : "NA";
    }

    public String getBillingAddressLines() {
        if (Objects.isNull(getBillingAddress())) {
            return "-";
        }

        return (StringUtils.isNotBlank(this.billingAddress.getAddressLine1())
                ? (this.billingAddress.getAddressLine1() + ",")
                : "") +
                (StringUtils.isNotBlank(this.billingAddress.getAddressLine2())
                        ? (this.billingAddress.getAddressLine2() + ",")
                        : "") +
                (StringUtils.isNotBlank(this.billingAddress.getLandmark())
                        ? ("Landmark: " + this.billingAddress.getLandmark())
                        : "");
    }

    public Double getTotalShipping() {
        return this.totalShipping;
    }

    public void setTotalShipping(Double totalShpping) {
        this.totalShipping = totalShpping;
    }

    public Double getTotalTax() {
        return this.totalTax;
    }

    public void setTotalTax(Double totalTax) {
        this.totalTax = totalTax;
    }

    public Double getTotalDiscount() {
        return this.totalDiscount;
    }

    public void setTotalDiscount(Double totalDiscount) {
        this.totalDiscount = totalDiscount;
    }

    public Double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Nullable
    public String getCouponApplied() {
        return couponApplied;
    }

    public void setCouponApplied(@Nullable String couponApplied) {
        this.couponApplied = couponApplied;
    }

    @Nullable
    public String getGstNo() {
        return this.gstNo;
    }

    public void setGstNo(@Nullable String gstNo) {
        this.gstNo = gstNo;
    }

    @Nullable
    public String getRedInvoiceDetails() {
        return redInvoiceDetails;
    }

    public void setRedInvoiceDetails(@Nullable String redInvoiceDetails) {
        this.redInvoiceDetails = redInvoiceDetails;
    }

    public SalesOrderStatus getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(SalesOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public SalesOrderType getOrderType() {
        return orderType;
    }

    public void setOrderType(SalesOrderType orderType) {
        this.orderType = orderType;
    }

    public PaymentInformation getPaymentInfo() {
        return this.paymentInfo;
    }

    public void setPaymentInfo(PaymentInformation paymentInfo) {
        this.paymentInfo = paymentInfo;
    }

    public boolean isIsExchangeOrder() {
        return this.isExchangeOrder;
    }

    public Set<CustomerPaymentApply> getOrderPayments() {
        return this.orderPayments;
    }

    public void setOrderPayments(Set<CustomerPaymentApply> orderPayments) {
        this.orderPayments = orderPayments;
    }

    public Set<CreditNoteCreditApply> getOrderCreditApplied() {
        return this.orderCreditApplied;
    }

    public void setOrderCreditApplied(Set<CreditNoteCreditApply> orderCreditApplied) {
        this.orderCreditApplied = orderCreditApplied;
    }

    public Set<CustomerPaymentRefund> getOrderPaymentRefunds() {
        return this.orderPaymentRefunds;
    }

    public void setOrderPaymentRefunds(Set<CustomerPaymentRefund> orderPaymentRefunds) {
        this.orderPaymentRefunds = orderPaymentRefunds;
    }

    public Set<CreditNoteRefund> getOrderCreditNotesRefunds() {
        return this.orderCreditNotesRefunds;
    }

    public void setOrderCreditNotesRefunds(Set<CreditNoteRefund> orderCreditNotesRefunds) {
        this.orderCreditNotesRefunds = orderCreditNotesRefunds;
    }

    public Set<SalesOrderPackage> getPackages() {
        return packages;
    }

    public void setPackages(Set<SalesOrderPackage> packages) {
        this.packages = packages;
    }

    public SalesOrderBackorderStatus getBackorderStatus() {
        return this.backorderStatus;
    }

    public void setBackorderStatus(SalesOrderBackorderStatus backorderStatus) {
        this.backorderStatus = backorderStatus;
    }

    public SalesOrderRefundStatus getRefundStatus() {
        return refundStatus;
    }

    public void setRefundStatus(SalesOrderRefundStatus refundStatus) {
        this.refundStatus = refundStatus;
    }

    public boolean isExchangeOrder() {
        return this.isExchangeOrder;
    }

    public void setExchangeOrder(boolean exchangeOrder) {
        isExchangeOrder = exchangeOrder;
    }

    public boolean getIsExchangeOrder() {
        return this.isExchangeOrder;
    }

    public void setIsExchangeOrder(boolean isExchangeOrder) {
        this.isExchangeOrder = isExchangeOrder;
    }

    public Double getInvoiceAmount() {
        return this.invoiceAmount;
    }

    public void setInvoiceAmount(Double invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    @Nullable
    public LocalDate getInvoiceDate() {
        return this.invoiceDate;
    }

    public void setInvoiceDate(@Nullable LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getInvoiceNumber() {
        return this.invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getInvoicePath() {
        return this.invoicePath;
    }

    public void setInvoicePath(String invoicePath) {
        this.invoicePath = invoicePath;
    }

    public boolean isFailMarkBySystem() {
        return this.failMarkBySystem;
    }

    public boolean getFailMarkBySystem() {
        return this.failMarkBySystem;
    }

    public void setFailMarkBySystem(boolean failMarkBySystem) {
        this.failMarkBySystem = failMarkBySystem;
    }

    public Set<LogEntry> getLogEntries() {
        return this.logEntries;
    }

    public void setLogEntries(Set<LogEntry> logEntries) {
        this.logEntries = logEntries;
    }

    @Nullable
    public AppUser getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(@Nullable AppUser createdBy) {
        this.createdBy = createdBy;
    }

    @Nullable
    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(@Nullable LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    @Nullable
    public AppUser getLastModifiedBy() {
        return this.lastModifiedBy;
    }

    public void setLastModifiedBy(@Nullable AppUser lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    @Nullable
    public LocalDateTime getLastModifiedDate() {
        return this.lastModifiedDate;
    }

    public void setLastModifiedDate(@Nullable LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    public Double calculateTotalRefundTax() {
        var totalRefundedTax = 0d;
        for (SalesOrderItem item : this.getItems()) {
            if (item.getRefundedQuantity() > 0) {
                Double discountAmount = item.getPrice() * (item.getDiscount() / 100);
                Double sellingRate = (item.getPrice() - discountAmount);
                double totalSellingAmount = sellingRate * item.getRefundedQuantity();

                Double iGST = item.getTax();

                double totalIGSTRefunded = totalSellingAmount * (iGST / 100);

                totalRefundedTax += totalIGSTRefunded;
            }
        }

        return totalRefundedTax;
    }

    public boolean isCompleted() {
        return Objects.equals(SalesOrderStatus.SHIPPED, getOrderStatus())
                || Objects.equals(SalesOrderStatus.DELIVERED, getOrderStatus());
    }

    public void addLogEntry(String entryDescription) {
        AppUser currentAppUser = GWSecurityUtils.getCurrentAppUser();
        this.addLogEntry(entryDescription, Objects.nonNull(currentAppUser) ? currentAppUser.getId() : -1L,
                Objects.nonNull(currentAppUser) ? currentAppUser.getUsername()
                        : UIInfoMessages.ORDER_LOG_AUTO_USER_NAME,
                Objects.nonNull(currentAppUser) ? currentAppUser.getName()
                        : UIInfoMessages.ORDER_LOG_AUTO_NAME);
    }

    public void addLogEntry(String entryDescription, Long userId, String userName, String name) {
        getLogEntries().add(new LogEntry(entryDescription, userId, userName, name));
    }

    public boolean isIncludeShipping() {
        return this.includeShipping;
    }

    public boolean getIncludeShipping() {
        return this.includeShipping;
    }

    public void setIncludeShipping(boolean includeShipping) {
        this.includeShipping = includeShipping;
    }

    public SalesOrderPaymentStatus getPaymentStatus() {
        Double totalPaid = 0D;
        if (CollectionUtils.isNotEmpty(getOrderPayments())) {
            for (CustomerPaymentApply orderPayment : getOrderPayments()) {
                totalPaid += orderPayment.getAmountApplied();
            }
        }

        if (totalPaid == 0) {
            this.paymentStatus = SalesOrderPaymentStatus.UNPAID;
        } else if (totalPaid < getTotalAmount()) {
            this.paymentStatus = SalesOrderPaymentStatus.PARTIALLY_PAID;
        } else {
            this.paymentStatus = SalesOrderPaymentStatus.PAID;
        }

        return this.paymentStatus;
    }

    public Double getTotalPaidAmount() {
        Double totalPaid = 0D;
        if (CollectionUtils.isNotEmpty(getOrderPayments())) {
            for (CustomerPaymentApply orderPayment : getOrderPayments()) {
                totalPaid += orderPayment.getAmountApplied();
            }
        }

        return totalPaid;
    }

    public void setPaymentStatus(SalesOrderPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getSubTotalFormatted() {
        return CommonUtils.formatToCurrency(getOrderSubTotal());
    }

    public void setSubTotalFormatted(String subTotalFormatted) {
        this.subTotalFormatted = subTotalFormatted;
    }

    public String getTotalDiscountFormatted() {
        return CommonUtils.formatToCurrency(getTotalDiscount());
    }

    public void setTotalDiscountFormatted(String totalDiscountFormatted) {
        this.totalDiscountFormatted = totalDiscountFormatted;
    }

    public String getTotalTaxFormatted() {
        return CommonUtils.formatToCurrency(getTotalTax());
    }

    public void setTotalTaxFormatted(String totalTaxFormatted) {
        this.totalTaxFormatted = totalTaxFormatted;
    }

    public String getTotalAmountFormatted() {
        return CommonUtils.formatToCurrency(getTotalAmount());
    }

    public void setTotalAmountFormatted(String totalAmountFormatted) {
        this.totalAmountFormatted = totalAmountFormatted;
    }
}