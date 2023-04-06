package com.xor.holdall.data.model.dashboard;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "creationDate" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
public class LedgerEntry extends AuditableEntity {

    @Nonnull
    @NotNull(message = "Please enter amount")
    @Min(value = 1, message = "Please enter amount")
    private Double amount = 0d;

    @Nonnull
    @NotNull(message = "Please select date")
    private LocalDate entryDate = null;

    public Double getAmount() {
        return this.amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public LocalDate getEntryDate() {
        return this.entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }
}
