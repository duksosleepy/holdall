package com.xor.holdall.data.model.salesorder.creditnote;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "id", "creditNoteNo" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy" })
public class CreditNote extends ApprovableEntity implements HasRestConnectionExternalData {

    private String creditNoteNo;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = true)
    private Customer cutsomer;

    @JsonIgnore
    @NotNull
    @OneToOne
    @JoinColumn(name = "sales_return_id")
    private SalesReturn forReturn;

    @NotEmpty(message = "Please add credit items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "credit_note_id")
    private Set<CreditNoteItem> items;

    @NotNull
    @Column(nullable = false)
    private LocalDate orderDate = LocalDate.now();

    @NotNull
    @Column(nullable = false)
    private Double totalAmount;

    @Nonnull
    @NotNull
    @OneToMany(mappedBy = "creditNote")
    private Set<CreditNoteCreditApply> appliedOn = new HashSet<>();

    @Nonnull
    @NotNull
    @OneToMany(mappedBy = "creditNote")
    private Set<CreditNoteRefund> refunds = new HashSet<>();

    @JsonIgnore
    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "credit_note_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public CreditNote() {
    }

    public CreditNote(SalesReturn salesReturn) {
        this.setCutsomer(salesReturn.getForOrder().getCustomer());
        this.setApprovalStatus(ApprovalStatus.APPROVED);
        this.setOrderDate(LocalDate.now());
        this.setForReturn(salesReturn);
        this.items = new HashSet<>();
        salesReturn.getItems().forEach(item -> {
            this.items.add(new CreditNoteItem(item));
        });
    }

    public String getCreditNoteNo() {
        return this.creditNoteNo;
    }

    public void setCreditNoteNo(String creditNoteNo) {
        this.creditNoteNo = creditNoteNo;
    }

    public Customer getCutsomer() {
        return this.cutsomer;
    }

    public void setCutsomer(Customer cutsomer) {
        this.cutsomer = cutsomer;
    }

    public SalesReturn getForReturn() {
        return this.forReturn;
    }

    public void setForReturn(SalesReturn forReturn) {
        this.forReturn = forReturn;
    }

    public Set<CreditNoteItem> getItems() {
        return this.items;
    }

    public void setItems(Set<CreditNoteItem> items) {
        this.items = items;
    }

    public LocalDate getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public Double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Set<CreditNoteCreditApply> getAppliedOn() {
        return this.appliedOn;
    }

    public void setAppliedOn(Set<CreditNoteCreditApply> appliedOn) {
        this.appliedOn = appliedOn;
    }

    public Set<CreditNoteRefund> getRefunds() {
        return this.refunds;
    }

    public void setRefunds(Set<CreditNoteRefund> refunds) {
        this.refunds = refunds;
    }

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

    public Double calculateRemainingCredits() {
        Double remainingCredits = totalAmount;
        for (CreditNoteCreditApply creditNoteApply : this.appliedOn) {
            remainingCredits -= creditNoteApply.getAmountApplied();
        }

        for (CreditNoteRefund creditNoteRefund : this.refunds) {
            remainingCredits -= creditNoteRefund.getRefundAmount();
        }

        return Math.round(remainingCredits * 100) / 100d;
    }
}
