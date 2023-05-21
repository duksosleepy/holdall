package com.xor.holdall.data.model.salesreturn;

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
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "salesReturnNo"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesReturn extends ApprovableEntity {
    private String salesReturnNo;

    @NotNull
    @OneToOne
    @JoinColumn(name = "for_order_id")
    private SalesOrder forOrder;

    @NotEmpty(message = "Please add refund items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "sales_refund_id")
    private Set<SalesReturnItem> items;

    @NotNull
    @Column(nullable = false)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private LocalDate orderDate = LocalDate.now();

    private double totalReturnAmount;

    @NotNull
    @OneToOne
    @JoinColumn(name = "return_reason_id")
    private SalesReturnReason returnReason;

    private String returnDetails = "";

    private String returnNotes = "";

    @OneToMany
    @JoinColumn(name = "sales_return_id", nullable = true)
    private List<CustomerPaymentRefund> associatedRefunds;


    public String getSalesReturnNo() {
        return salesReturnNo;
    }

    public void setSalesReturnNo(String salesReturnNo) {
        this.salesReturnNo = salesReturnNo;
    }

    public SalesOrder getForOrder() {
        return forOrder;
    }

    public void setForOrder(SalesOrder forOrder) {
        this.forOrder = forOrder;
    }

    public Set<SalesReturnItem> getItems() {
        return items;
    }

    public void setItems(Set<SalesReturnItem> items) {
        this.items = items;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalReturnAmount() {
        return totalReturnAmount;
    }

    public void setTotalReturnAmount(double totalReturnAmount) {
        this.totalReturnAmount = totalReturnAmount;
    }

    public SalesReturnReason getReturnReason() {
        return returnReason;
    }

    public void setReturnReason(SalesReturnReason returnReason) {
        this.returnReason = returnReason;
    }

    public String getReturnDetails() {
        return returnDetails;
    }

    public void setReturnDetails(String returnDetails) {
        this.returnDetails = returnDetails;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public List<CustomerPaymentRefund> getAssociatedRefunds() {
        return associatedRefunds;
    }

    public void setAssociatedRefunds(List<CustomerPaymentRefund> associatedRefunds) {
        this.associatedRefunds = associatedRefunds;
    }
}
