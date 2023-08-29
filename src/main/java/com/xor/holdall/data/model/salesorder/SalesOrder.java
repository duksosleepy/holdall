package com.xor.holdall.data.model.salesorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.FormattingUtils;
import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.accessvalueresolvers.SalesAccessValueResolver;
import com.xor.holdall.data.model.LogEntry;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPackagingStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPaymentStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderShippingStatus;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.utils.SalesOrderUtils;
import com.xor.holdall.utils.UIInfoMessages;
import dev.hilla.Nonnull;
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
        "creationDate"}, defaultSortDirection = Direction.DESC,
        accessValidationProperty = {"warehouse"},
        accessorValueResolver = SalesAccessValueResolver.class)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesOrder extends ApprovableEntity {

    @Transient
    @JsonProperty("totalPaidAmount")
    public double totalPaidAmount;
    @Transient
    @JsonProperty("totalRefundedAmount")
    public double totalRefundedAmount;
    @Transient
    @JsonProperty("paymentStatus")
    public SalesOrderPaymentStatus paymentStatus;
    @Transient
    @JsonProperty("packagingStatus")
    public SalesOrderPackagingStatus packagingStatus;
    @Transient
    @JsonProperty("shippingStatus")
    public SalesOrderShippingStatus shippingStatus;

    @Nullable
    @ManyToOne
    protected AppUser createdBy;
    @Nullable
    protected LocalDateTime creationDate = LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID);
    @Nullable
    @ManyToOne
    protected AppUser lastModifiedBy;
    @Nullable
    @LastModifiedDate
    protected LocalDateTime lastModifiedDate = LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID);
    private String orderNo;
    @NotNull
    @ManyToOne
    @JoinColumn(name = "so_customer_id")
    private Customer customer;
    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;
    @NotEmpty(message = "Please add order items")
    @OneToMany(cascade = CascadeType.ALL)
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
    private SalesOrderDeliveryType deliveryType;
    private Double orderSubTotal;
    private Double totalShipping;
    private Double totalTax;
    private Double totalDiscount;
    private double loyaltyPointsApplied;
    private Double totalAmount;
    @Nullable
    private String couponApplied = "";
    @Nullable
    private String gstNo;
    @Nullable
    @Column(columnDefinition = "text default ''")
    private String redInvoiceDetails;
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
    @Nonnull
    @OrderBy("creationDate DESC")
    @ElementCollection
    private Set<LogEntry> logEntries = new HashSet<>();
    @Transient
    @Nonnull
    @JsonProperty("includeShipping")
    private boolean includeShipping = true;

    @Transient
    @JsonProperty("orderSubTotalFormatted")
    private String orderSubTotalFormatted;

    @Transient
    @JsonProperty("totalShippingFormatted")
    private String totalShippingFormatted;

    @Transient
    @JsonProperty("totalDiscountFormatted")
    private String totalDiscountFormatted;

    @Transient
    @JsonProperty("loyaltyPointsAppliedFormatted")
    private String loyaltyPointsAppliedFormatted;

    @Transient
    @JsonProperty("totalAmountFormatted")
    private String totalAmountFormatted;

    @Transient
    @JsonProperty("totalRefundedAmountFormatted")
    private String totalRefundedAmountFormatted;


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

    public SalesOrderShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(SalesOrderShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    public SalesOrderDeliveryType getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(SalesOrderDeliveryType deliveryType) {
        this.deliveryType = deliveryType;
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

    public String getShippingAddressLines() {
        return getAddressLines(getShippingAddress());
    }

    public String getBillingAddressLines() {
        return getAddressLines(getBillingAddress());
    }

    private String getAddressLines(PostalAddress address) {
        if (Objects.isNull(address)) {
            return "-";
        }

        return (StringUtils.isNotBlank(address.getStreet())
                ? (address.getStreet() + ",")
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

    public Double getLoyaltyPointsApplied() {
        return loyaltyPointsApplied;
    }

    public void setLoyaltyPointsApplied(Double loyaltyPointsApplied) {
        this.loyaltyPointsApplied = loyaltyPointsApplied;
    }

    public Double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Nullable
    public String getCouponApplied() {
        return StringUtils.isNotBlank(couponApplied) ? couponApplied : "-";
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

    public double getTotalPaidAmount() {
        return SalesOrderUtils.calculateTotalPaidAmount(this);
    }

    public double getTotalRefundedAmount() {
        return SalesOrderUtils.calculateTotalRefundAmount(this);
    }

    public SalesOrderPaymentStatus getPaymentStatus() {
        return SalesOrderUtils.getPaymentStatusForOrder(this);
    }

    public SalesOrderPackagingStatus getPackagingStatus() {
        return SalesOrderUtils.getPackagingStatusFromOrder(this);
    }

    public SalesOrderShippingStatus getShippingStatus() {
        return SalesOrderUtils.getShippingStatusFromOrder(this);
    }

    public String getOrderSubTotalFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(orderSubTotal));
    }

    public String getTotalShippingFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalShipping));
    }

    public String getTotalDiscountFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalDiscount));
    }

    public String getLoyaltyPointsAppliedFormatted() {
        return CommonUtils.round(loyaltyPointsApplied, false);
    }

    public String getTotalAmountFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalAmount));
    }

    public String getTotalRefundedAmountFormatted() {
        return " -" + CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(getTotalRefundedAmount()));
    }
}