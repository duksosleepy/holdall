package com.xor.holdall.data.model.salesinvoice;

import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;

public class SalesInvoiceMinimalData {

    private long id;

    @Nonnull
    private LocalDate invoiceDate;

    @Nonnull
    private LocalDateTime creationDate;

    @Nonnull
    private String invoiceNo;

    @Nonnull
    private String orderNo;

    @Nonnull
    private String customerName;

    @Nonnull
    private double totalAmount;

    @Nonnull
    private double refundedAmount;

    @Nonnull
    private String warehouseName;

    @Nonnull
    private String invoicePath = "";

    @Nonnull
    private boolean havePayments = false;

    public SalesInvoiceMinimalData() {
    }

    public SalesInvoiceMinimalData(SalesInvoice invoice) {
        this.id = invoice.getId();
        this.invoiceDate = invoice.getInvoiceDate();
        this.creationDate = invoice.getCreationDate();
        this.invoiceNo = invoice.getInvoiceNo();
        this.orderNo = (Objects.nonNull(invoice.getSalesOrder()) ? invoice.getSalesOrder().getOrderNo() : "-");
        this.customerName = invoice.getCustomer().getFullName();
        this.totalAmount = invoice.getTotalAmount();
        this.warehouseName = invoice.getWarehouse().getName();
        this.refundedAmount = EComAppUtils.calculateSalesInvoiceTotalRefundAmount(invoice);
        this.invoicePath = invoice.getInvoicePath();
        this.havePayments = CollectionUtils.isNotEmpty(invoice.getOrderPayments());
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getRefundedAmount() {
        return refundedAmount;
    }

    public void setRefundedAmount(double refundedAmount) {
        this.refundedAmount = refundedAmount;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public void setWarehouseName(String warehouseName) {
        this.warehouseName = warehouseName;
    }

    public String getInvoicePath() {
        return invoicePath;
    }

    public void setInvoicePath(String invoicePath) {
        this.invoicePath = invoicePath;
    }

    public boolean isHavePayments() {
        return havePayments;
    }

    public void setHavePayments(boolean havePayments) {
        this.havePayments = havePayments;
    }
}
