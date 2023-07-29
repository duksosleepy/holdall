package com.xor.holdall.data.model.salesinvoice;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.accessvalueresolvers.SalesAccessValueResolver;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.SOShippingDetails;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.utils.EComAppUtils;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"invoiceNo", "customer.firstName",
        "customer.lastName", "customer.mobileNo"},
        defaultSortProperties = {"creationDate"}, defaultSortDirection = Sort.Direction.DESC,
        accessValidationProperty = {"warehouse", "createdBy"},
        accessorValueResolver = SalesAccessValueResolver.class)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesInvoice extends AuditableEntity {

    @JsonView(value = {JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String invoiceNo;

    @JsonView(value = {JsonDataView.CompleteData.class})
    @NotEmpty(message = "Please add items to invoice")
    @OneToMany(cascade = CascadeType.ALL)
    private Set<SalesInvoiceItem> items;

    @JsonView(value = {JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    @Nonnull
    @NotNull
    @Enumerated(EnumType.STRING)
    private SalesInvoiceType invoiceType;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "invoice_customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private PostalAddress billingAddress;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "shipping_address_id")
    private PostalAddress shippingAddress;

    @Nullable
    private SOShippingDetails shippingDetails;

    private Double orderSubTotal;

    private Double totalShipping;

    private Double totalTax;

    private Double totalDiscount;

    private Double loyaltyPointsApplied;

    private Double totalAmount;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "voucher_applied_id", nullable = true)
    private SalesInvoiceVoucher voucherApplied;

    @Nullable
    @Column(columnDefinition = "text default ''")
    private String redInvoiceDetails;

    @Nullable
    private LocalDate invoiceDate = null;

    private String invoicePath = "";

    @JsonIgnore
    @Nullable
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sales_order_id", nullable = true)
    private SalesOrder salesOrder;

    @NotNull
    @OneToMany(mappedBy = "onInvoice")
    private Set<CustomerPaymentApply> orderPayments = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "appliedOnInvoice")
    private Set<CreditNoteCreditApply> orderCreditApplied = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "onInvoice")
    private Set<CustomerPaymentRefund> orderPaymentRefunds = new HashSet<>();

    @NotNull
    @OneToMany(mappedBy = "onInvoice")
    private Set<CreditNoteRefund> orderCreditNotesRefunds = new HashSet<>();

    private boolean isExchangeInvoice = false;

    @Transient
    private String orderSubTotalFormatted;

    @Transient
    private String totalShippingFormatted;

    @Transient
    private String totalTaxFormatted;

    @Transient
    private String totalDiscountFormatted;

    @Transient
    private String loyaltyPointsAppliedFormatted;

    @Transient
    private String totalAmountFormatted;

    @Transient
    private String totalAmountRefundedFormatted;

    @Transient
    private String voucherAppliedFormatted;

    public String getInvoiceNo() {
        return invoiceNo;
    }

    public void setInvoiceNo(String invoiceNo) {
        this.invoiceNo = invoiceNo;
    }

    public Set<SalesInvoiceItem> getItems() {
        return items;
    }

    public void setItems(Set<SalesInvoiceItem> items) {
        this.items = items;
    }

    @Nonnull
    public SalesInvoiceType getInvoiceType() {
        return invoiceType;
    }

    public void setInvoiceType(@Nonnull SalesInvoiceType invoiceType) {
        this.invoiceType = invoiceType;
    }

    public Customer getCustomer() {
        return customer;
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

    public PostalAddress getBillingAddress() {
        return billingAddress;
    }

    public void setBillingAddress(PostalAddress billingAddress) {
        this.billingAddress = billingAddress;
    }

    public PostalAddress getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(PostalAddress shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    @Nullable
    public SOShippingDetails getShippingDetails() {
        return shippingDetails;
    }

    public void setShippingDetails(@Nullable SOShippingDetails shippingDetails) {
        this.shippingDetails = shippingDetails;
    }

    public Double getOrderSubTotal() {
        return orderSubTotal;
    }

    public void setOrderSubTotal(Double orderSubTotal) {
        this.orderSubTotal = orderSubTotal;
    }

    public Double getTotalShipping() {
        return totalShipping;
    }

    public void setTotalShipping(Double totalShipping) {
        this.totalShipping = totalShipping;
    }

    public Double getTotalTax() {
        return totalTax;
    }

    public void setTotalTax(Double totalTax) {
        this.totalTax = totalTax;
    }

    public Double getTotalDiscount() {
        return totalDiscount;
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
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    @Nullable
    public SalesInvoiceVoucher getVoucherApplied() {
        return voucherApplied;
    }

    public void setVoucherApplied(@Nullable SalesInvoiceVoucher voucherApplied) {
        this.voucherApplied = voucherApplied;
    }

    @Nullable
    public String getRedInvoiceDetails() {
        return redInvoiceDetails;
    }

    public void setRedInvoiceDetails(@Nullable String redInvoiceDetails) {
        this.redInvoiceDetails = redInvoiceDetails;
    }

    @Nullable
    public LocalDate getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(@Nullable LocalDate invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public String getInvoicePath() {
        return invoicePath;
    }

    public void setInvoicePath(String invoicePath) {
        this.invoicePath = invoicePath;
    }

    @Nullable
    public SalesOrder getSalesOrder() {
        return salesOrder;
    }

    public void setSalesOrder(@Nullable SalesOrder salesOrder) {
        this.salesOrder = salesOrder;
    }

    public Set<CustomerPaymentApply> getOrderPayments() {
        return orderPayments;
    }

    public void setOrderPayments(Set<CustomerPaymentApply> orderPayments) {
        this.orderPayments = orderPayments;
    }

    public Set<CreditNoteCreditApply> getOrderCreditApplied() {
        return orderCreditApplied;
    }

    public void setOrderCreditApplied(Set<CreditNoteCreditApply> orderCreditApplied) {
        this.orderCreditApplied = orderCreditApplied;
    }

    public Set<CustomerPaymentRefund> getOrderPaymentRefunds() {
        return orderPaymentRefunds;
    }

    public void setOrderPaymentRefunds(Set<CustomerPaymentRefund> orderPaymentRefunds) {
        this.orderPaymentRefunds = orderPaymentRefunds;
    }

    public Set<CreditNoteRefund> getOrderCreditNotesRefunds() {
        return orderCreditNotesRefunds;
    }

    public void setOrderCreditNotesRefunds(Set<CreditNoteRefund> orderCreditNotesRefunds) {
        this.orderCreditNotesRefunds = orderCreditNotesRefunds;
    }

    public boolean isExchangeInvoice() {
        return isExchangeInvoice;
    }

    public void setExchangeInvoice(boolean exchangeInvoice) {
        isExchangeInvoice = exchangeInvoice;
    }

    public String getOrderSubTotalFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(orderSubTotal));
    }

    public String getTotalShippingFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalShipping));
    }

    public String getTotalTaxFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(totalTax));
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

    public String getTotalAmountRefundedFormatted() {
        return CommonUtils.removeLastTwoChar(CommonUtils.formatToCurrency(EComAppUtils.calculateSalesInvoiceTotalRefundAmount(this)));
    }

    public double getTotalAmountRefunded() {
        return EComAppUtils.calculateSalesInvoiceTotalRefundAmount(this);
    }

    public String getVoucherAppliedFormatted() {
        return Objects.nonNull(voucherApplied) ? voucherApplied.getVoucherCode() : "-";
    }
}
