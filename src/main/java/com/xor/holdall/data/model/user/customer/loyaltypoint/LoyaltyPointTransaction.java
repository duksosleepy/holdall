package com.xor.holdall.data.model.user.customer.loyaltypoint;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class LoyaltyPointTransaction extends AbstractEntity {

    @NotNull
    private double points;

    @NotNull
    @Enumerated(EnumType.STRING)
    private LoyaltyPointTransactionType transactionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    private LoyaltyPointReferenceType referenceType;

    @NotNull
    private long referenceId;

    @Nullable
    @ManyToOne
    @JoinColumn(nullable = false)
    private Customer customer;

    private LocalDateTime creationDate = LocalDateTime.now();

    public double getPoints() {
        return points;
    }

    public void setPoints(double points) {
        this.points = points;
    }

    public LoyaltyPointTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(LoyaltyPointTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public LoyaltyPointReferenceType getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(LoyaltyPointReferenceType referenceType) {
        this.referenceType = referenceType;
    }

    public long getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(long referenceId) {
        this.referenceId = referenceId;
    }

    @Nullable
    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(@Nullable Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }
}
