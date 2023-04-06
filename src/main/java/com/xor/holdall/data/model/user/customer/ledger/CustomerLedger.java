package com.xor.holdall.data.model.user.customer.ledger;

import dev.hilla.Nonnull;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomerLedger implements Serializable {

    private LocalDate startDate;

    private LocalDate endDate;

    private List<@Nonnull CustomerLedgerEntry> entries = new ArrayList<>();

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return this.endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public List<CustomerLedgerEntry> getEntries() {
        return this.entries;
    }

    public void setEntries(List<CustomerLedgerEntry> entries) {
        this.entries = entries;
    }
}
