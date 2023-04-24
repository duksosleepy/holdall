package com.xor.holdall.data.model.salesorder.minimaldata;

import com.xor.holdall.data.model.salesorder.*;
import com.xor.holdall.data.model.warehouse.Warehouse;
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
    private String packagingSlipPath;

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
    private SOShippingDetails shippingDetails = new SOShippingDetails();

    @Nonnull
    private SalesOrderPaymentStatus paymentStatus;

    public SalesOrderMinimalData(SalesOrder order) {
        this.id = order.getId();
        this.orderNo = order.getOrderNo();
        this.customerName = order.getCustomer().getName();
        this.customerUsername = order.getCustomer().getEmail();
        this.customerMobileNo = order.getCustomer().getMobileNo();
        this.invoicePath = order.getInvoicePath();
        this.packagingSlipPath = order.getPackagingSlipPath();
        this.creationDate = order.getCreationDate();
        this.refundedAmount = order.getRefundedAmount();
        this.totalAmount = order.getTotalAmount();
        this.orderStatus = order.getOrderStatus();
        this.backorderStatus = order.getBackorderStatus();
        this.refundStatus = order.getRefundStatus();
        this.shippingDetails = order.getShippingDetails();
        this.isExchangeOrder = order.isExchangeOrder();
        this.warehouse = order.getWarehouse();
        this.paymentStatus = order.getPaymentStatus();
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

    public String getPackagingSlipPath() {
        return this.packagingSlipPath;
    }

    public void setPackagingSlipPath(String packagingSlipPath) {
        this.packagingSlipPath = packagingSlipPath;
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

    public SOShippingDetails getShippingDetails() {
        return this.shippingDetails;
    }

    public void setShippingDetails(SOShippingDetails shippingDetails) {
        this.shippingDetails = shippingDetails;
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
}