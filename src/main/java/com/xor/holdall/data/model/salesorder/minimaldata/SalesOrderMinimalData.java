package com.xor.holdall.data.model.salesorder.minimaldata;

import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderBackorderStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderRefundStatus;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.SalesOrderUtils;
import dev.hilla.Nonnull;

import java.time.LocalDateTime;

public class SalesOrderMinimalData {
    @Nonnull
    private Long id;

    @Nonnull
    private String orderNo;

    @Nonnull
    private String customerName;

    @Nonnull
    private String customerUsername;

    @Nonnull
    private String customerMobileNo;

    private Warehouse warehouse;

    @Nonnull
    private String invoicePath;

    @Nonnull
    private LocalDateTime creationDate;

    @Nonnull
    private Double refundedAmount;

    @Nonnull
    private Double totalAmount;

    @Nonnull
    private SalesOrderStatus orderStatus;

    @Nonnull
    private SalesOrderBackorderStatus backorderStatus = SalesOrderBackorderStatus.IN_STOCK_ORDER;

    @Nonnull
    private SalesOrderRefundStatus refundStatus = SalesOrderRefundStatus.NO_REFUND;

    @Nonnull
    private boolean isExchangeOrder;

    @Nonnull
    private SalesOrderPaymentStatus paymentStatus;

    @Nonnull
    private SalesOrderPackagingStatus packagingStatus;

    @Nonnull
    private SalesOrderShippingStatus shippingStatus;

    @Nonnull
    private SalesOrderShippingStatus deliveredStatus;

    public SalesOrderMinimalData(SalesOrder order) {
        this.id = order.getId();
        this.orderNo = order.getOrderNo();
        this.customerName = order.getCustomer().getName();
        this.customerUsername = order.getCustomer().getEmail();
        this.customerMobileNo = order.getCustomer().getMobileNo();
        this.creationDate = order.getCreationDate();
        this.refundedAmount = SalesOrderUtils.calculateTotalRefundAmount(order);
        this.totalAmount = order.getTotalAmount();
        this.orderStatus = order.getOrderStatus();
        this.backorderStatus = order.getBackorderStatus();
        this.refundStatus = order.getRefundStatus();
        this.isExchangeOrder = order.isExchangeOrder();
        this.warehouse = order.getWarehouse();
        this.paymentStatus = SalesOrderUtils.getPaymentStatusForOrder(order);
        this.packagingStatus = SalesOrderUtils.getPackagingStatusFromOrder(order);
        this.shippingStatus = SalesOrderUtils.getShippingStatusFromOrder(order);
        this.deliveredStatus = SalesOrderUtils.getDeliveredStatusFromOrder(order);
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getCustomerName() {
        return this.customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerUsername() {
        return this.customerUsername;
    }

    public void setCustomerUsername(String customerUsername) {
        this.customerUsername = customerUsername;
    }

    public String getCustomerMobileNo() {
        return this.customerMobileNo;
    }

    public void setCustomerMobileNo(String customerMobileNo) {
        this.customerMobileNo = customerMobileNo;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public String getInvoicePath() {
        return this.invoicePath;
    }

    public void setInvoicePath(String invoicePath) {
        this.invoicePath = invoicePath;
    }

    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public Double getRefundedAmount() {
        return this.refundedAmount;
    }

    public void setRefundedAmount(Double refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public Double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public SalesOrderStatus getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(SalesOrderStatus orderStatus) {
        this.orderStatus = orderStatus;
    }

    public SalesOrderBackorderStatus getBackorderStatus() {
        return this.backorderStatus;
    }

    public void setBackorderStatus(SalesOrderBackorderStatus backorderStatus) {
        this.backorderStatus = backorderStatus;
    }

    public SalesOrderRefundStatus getRefundStatus() {
        return this.refundStatus;
    }

    public void setRefundStatus(SalesOrderRefundStatus refundStatus) {
        this.refundStatus = refundStatus;
    }

    public boolean isExchangeOrder() {
        return isExchangeOrder;
    }

    public void setExchangeOrder(boolean exchangeOrder) {
        isExchangeOrder = exchangeOrder;
    }

    public SalesOrderPaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(SalesOrderPaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public SalesOrderPackagingStatus getPackagingStatus() {
        return packagingStatus;
    }

    public void setPackagingStatus(SalesOrderPackagingStatus packagingStatus) {
        this.packagingStatus = packagingStatus;
    }

    public SalesOrderShippingStatus getShippingStatus() {
        return shippingStatus;
    }

    public void setShippingStatus(SalesOrderShippingStatus shippingStatus) {
        this.shippingStatus = shippingStatus;
    }

    public SalesOrderShippingStatus getDeliveredStatus() {
        return deliveredStatus;
    }

    public void setDeliveredStatus(SalesOrderShippingStatus deliveredStatus) {
        this.deliveredStatus = deliveredStatus;
    }
}