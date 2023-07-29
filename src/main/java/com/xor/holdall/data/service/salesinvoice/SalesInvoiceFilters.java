package com.xor.holdall.data.service.salesinvoice;

import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.util.List;

public class SalesInvoiceFilters {
    @Nonnull
    private String filter = "";

    @Nullable
    private LocalDate startDateFilter;

    @Nullable
    private LocalDate endDateFilter;

    @Nonnull
    private List<Warehouse> warehouses;

    public String getFilter() {
        return filter;
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }

    @Nullable
    public LocalDate getStartDateFilter() {
        return startDateFilter;
    }

    public void setStartDateFilter(@Nullable LocalDate startDateFilter) {
        this.startDateFilter = startDateFilter;
    }

    public LocalDate getStartDateFilterSafe() {
        if (this.startDateFilter == null) {
            return LocalDate.of(1990, 1, 1);
        }
        return this.startDateFilter;
    }

    @Nullable
    public LocalDate getEndDateFilter() {
        return endDateFilter;
    }

    public void setEndDateFilter(@Nullable LocalDate endDateFilter) {
        this.endDateFilter = endDateFilter;
    }

    public LocalDate getEndDateFilterSafe() {
        if (this.endDateFilter == null) {
            return LocalDate.now();
        }
        return this.endDateFilter;
    }

    public List<Warehouse> getWarehouses() {
        return warehouses;
    }

    public void setWarehouses(List<Warehouse> warehouses) {
        this.warehouses = warehouses;
    }
}
