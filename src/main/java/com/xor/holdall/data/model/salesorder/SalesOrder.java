package com.xor.holdall.data.model.salesorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPaymentStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salesorder.trackingdetails.SalesOrderTrackingDetails;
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
import java.util.*;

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
    @JsonView({JsonDataView.CompleteData.class})
    protected AppUser lastModifiedBy;

    @Nullable
    @LastModifiedDate
    @JsonView({JsonDataView.CompleteData.class})
    protected LocalDateTime lastModifiedDate = LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID);

    private String orderNo;

    private String externalSalesOrderNumber = "";

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "so_customer_id")
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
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
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private LocalDate orderDate = LocalDate.now();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private PostalAddress billingAddress;

    //    @NotNull
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "shipping_address_id")
    private PostalAddress shippingAddress;

    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private Double orderSubTotal;

    @JsonView({JsonDataView.CompleteData.class})
    private Double totalShipping;

    @JsonView({JsonDataView.CompleteData.class})
    private Double totalTax;

    @JsonView({JsonDataView.CompleteData.class})
    private Double totalDiscount;

    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private Double totalAmount;

    @Nullable
    private String couponApplied = "";


    @Nullable
    @LastModifiedDate
    @JsonView({JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String gstNo;

    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private Double refundedAmount = 0d;

    private Double invoiceAmount = 0d;

    @Nullable
    private LocalDate invoiceDate = null;

    private String invoiceNumber = "";

    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private String invoicePath = "";

    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private String packagingSlipPath = "";

    private boolean failMarkBySystem = false;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private SalesOrderStatus orderStatus = SalesOrderStatus.DRAFT;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private SalesOrderType orderType = SalesOrderType.ONLINE_ORDER;

    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private SalesOrderRefundStatus refundStatus = SalesOrderRefundStatus.NO_REFUND;

    @Nonnull
    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private SalesOrderBackorderStatus backorderStatus = SalesOrderBackorderStatus.IN_STOCK_ORDER;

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

    @Nonnull
    @NotNull
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private SOShippingDetails shippingDetails = new SOShippingDetails();

    @Nonnull
    @NotNull
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private String refundReason = "";

    @Nonnull
    @OrderBy("creationDate DESC")
    @ElementCollection
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private Set<LogEntry> logEntries = new HashSet<>();

    @Nonnull
    @JsonView({JsonDataView.CompleteData.class})
    @ElementCollection
    @CollectionTable(name = "sales_order_tracking_details")
    private List<SalesOrderTrackingDetails> trackingDetails = new ArrayList<>();

    @Transient
    @Nonnull
    private boolean includeShipping = true;

    @Transient
    @Nonnull
    private SalesOrderPaymentStatus paymentStatus;

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getExternalSalesOrderNumber() {
        return this.externalSalesOrderNumber;
    }

    public void setExternalSalesOrderNumber(String externalSalesOrderNumber) {
        this.externalSalesOrderNumber = externalSalesOrderNumber;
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

        StringBuilder addressBuilder = new StringBuilder();

        addressBuilder.append(StringUtils.isNotBlank(this.shippingAddress.getAddressLine1())
                ? (this.shippingAddress.getAddressLine1() + ",")
                : "");
        addressBuilder.append(StringUtils.isNotBlank(this.shippingAddress.getAddressLine2())
                ? (this.shippingAddress.getAddressLine2() + ",")
                : "");

        addressBuilder.append(StringUtils.isNotBlank(this.shippingAddress.getLandmark())
                ? ("Landmark: " + this.shippingAddress.getLandmark())
                : "");

        return addressBuilder.toString();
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

        StringBuilder addressBuilder = new StringBuilder();

        addressBuilder.append(StringUtils.isNotBlank(this.billingAddress.getAddressLine1())
                ? (this.billingAddress.getAddressLine1() + ",")
                : "");
        addressBuilder.append(StringUtils.isNotBlank(this.billingAddress.getAddressLine2())
                ? (this.billingAddress.getAddressLine2() + ",")
                : "");

        addressBuilder.append(StringUtils.isNotBlank(this.billingAddress.getLandmark())
                ? ("Landmark: " + this.billingAddress.getLandmark())
                : "");

        return addressBuilder.toString();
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

    public String getGstNo() {
        return this.gstNo;
    }

    public void setGstNo(String gstNo) {
        this.gstNo = gstNo;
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

    public SOShippingDetails getShippingDetails() {
        return this.shippingDetails;
    }

    public void setShippingDetails(SOShippingDetails shippingDetails) {
        this.shippingDetails = shippingDetails;
    }

    public Double getRefundedAmount() {
        return this.refundedAmount;
    }

    public void setRefundedAmount(Double refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public SalesOrderRefundStatus getRefundStatus() {
        return this.refundStatus;
    }

    public void setRefundStatus(SalesOrderRefundStatus refundStatus) {
        this.refundStatus = refundStatus;
    }

    public SalesOrderBackorderStatus getBackorderStatus() {
        return this.backorderStatus;
    }

    public void setBackorderStatus(SalesOrderBackorderStatus backorderStatus) {
        this.backorderStatus = backorderStatus;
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

    public String getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(String refundReson) {
        this.refundReason = refundReson;
    }

    public Double getInvoiceAmount() {
        return this.invoiceAmount;
    }

    public void setInvoiceAmount(Double invoiceAmount) {
        this.invoiceAmount = invoiceAmount;
    }

    public LocalDate getInvoiceDate() {
        return this.invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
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

    public String getPackagingSlipPath() {
        return this.packagingSlipPath;
    }

    public void setPackagingSlipPath(String packagingSlipPath) {
        this.packagingSlipPath = packagingSlipPath;
    }

    public Set<LogEntry> getLogEntries() {
        return this.logEntries;
    }

    public void setLogEntries(Set<LogEntry> logEntries) {
        this.logEntries = logEntries;
    }

    public AppUser getCreatedBy() {
        return this.createdBy;
    }

    public void setCreatedBy(AppUser createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public AppUser getLastModifiedBy() {
        return this.lastModifiedBy;
    }

    public void setLastModifiedBy(AppUser lastModifiedBy) {
        this.lastModifiedBy = lastModifiedBy;
    }

    public LocalDateTime getLastModifiedDate() {
        return this.lastModifiedDate;
    }

    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    public List<SalesOrderTrackingDetails> getTrackingDetails() {
        return this.trackingDetails;
    }

    public void setTrackingDetails(List<SalesOrderTrackingDetails> trackingDetails) {
        this.trackingDetails = trackingDetails;
    }

    public Double calculateTotalRefundTax() {
        if (this.getRefundedAmount() > 0) {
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

        return 0d;
    }

    public boolean isCompleted() {
        return Objects.equals(SalesOrderStatus.SHIPPED, getOrderStatus())
                || Objects.equals(SalesOrderStatus.DELIVERED, getOrderStatus());
    }

    public void addLogEntry(String entryDescription) {
        AppUser currentAppUser = GWSecurityUtils.getCurrentAppUser();
        this.addLogEntry(entryDescription, Objects.nonNull(currentAppUser) ? currentAppUser.getId() : -1l,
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

    public void setPaymentStatus(SalesOrderPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}