package com.xor.holdall.data.model.salesrefund;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import org.springframework.data.domain.Sort;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "salesRefundNo"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesOrderRefund extends ApprovableEntity {
    private String salesRefundNo;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "for_order_id")
    private SalesOrder forOrder;

    @NotEmpty(message = "Please add refund items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_refund_id")
    private Set<SalesOrderRefundItem> items;

    @NotNull
    @Column(nullable = false)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private LocalDate orderDate = LocalDate.now();

    private double totalRefundAmount;

    @NotNull
    @OneToOne
    @JoinColumn(name = "return_reason_id")
    private SalesRefundReason refundReason;

    private String refundDetails = "";

    private String refundNotes = "";

    @JsonIgnore
    @OneToMany(fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_refund_id", nullable = true)
    private List<CustomerPaymentRefund> associatedRefunds;

    public String getSalesRefundNo() {
        return salesRefundNo;
    }

    public void setSalesRefundNo(String salesRefundNo) {
        this.salesRefundNo = salesRefundNo;
    }

    public SalesOrder getForOrder() {
        return forOrder;
    }

    public void setForOrder(SalesOrder forOrder) {
        this.forOrder = forOrder;
    }

    public Set<SalesOrderRefundItem> getItems() {
        return items;
    }

    public void setItems(Set<SalesOrderRefundItem> items) {
        this.items = items;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalRefundAmount() {
        return totalRefundAmount;
    }

    public void setTotalRefundAmount(double totalRefundAmount) {
        this.totalRefundAmount = totalRefundAmount;
    }

    public SalesRefundReason getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(SalesRefundReason refundReason) {
        this.refundReason = refundReason;
    }

    public String getRefundDetails() {
        return refundDetails;
    }

    public void setRefundDetails(String refundDetails) {
        this.refundDetails = refundDetails;
    }

    public String getRefundNotes() {
        return refundNotes;
    }

    public void setRefundNotes(String refundNotes) {
        this.refundNotes = refundNotes;
    }

    public List<CustomerPaymentRefund> getAssociatedRefunds() {
        return associatedRefunds;
    }

    public void setAssociatedRefunds(List<CustomerPaymentRefund> associatedRefunds) {
        this.associatedRefunds = associatedRefunds;
    }
}