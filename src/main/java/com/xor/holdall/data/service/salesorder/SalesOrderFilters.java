package com.xor.holdall.data.service.salesorder;

import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nullable;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class SalesOrderFilters {
    @Nonnull
    private String filter = "";

    @Nullable
    private List<@Nonnull SalesOrderStatus> orderStatus;

    @Nullable
    private Boolean showExchangeOrders = null;

    @Nullable
    private LocalDate startDateFilter;

    @Nullable
    private LocalDate endDateFilter;

    @Nonnull
    private List<Warehouse> warehouses;


    public String getFilter() {
        return this.filter;
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }

    public LocalDate getStartDateFilter() {
        return this.startDateFilter;
    }

    public void setStartDateFilter(LocalDate startDateFilter) {
        this.startDateFilter = startDateFilter;
    }

    public LocalDate getStartDateFilterSafe() {
        if (this.startDateFilter == null) {
            return LocalDate.of(1990, 1, 1);
        }
        return this.startDateFilter;
    }

    public LocalDate getEndDateFilter() {
        return this.endDateFilter;
    }

    public void setEndDateFilter(LocalDate endDateFilter) {
        this.endDateFilter = endDateFilter;
    }

    public LocalDate getEndDateFilterSafe() {
        if (this.endDateFilter == null) {
            return LocalDate.now();
        }
        return this.endDateFilter;
    }

    public List<SalesOrderStatus> getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(List<SalesOrderStatus> orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Boolean getShowExchangeOrders() {
        return this.showExchangeOrders;
    }

    public void setShowExchangeOrders(Boolean showExchangeOrders) {
        this.showExchangeOrders = showExchangeOrders;
    }

    public boolean isEmpty() {
        return StringUtils.isBlank(this.filter) && Objects.isNull(this.startDateFilter)
                && Objects.isNull(this.endDateFilter);
    }

    public boolean isEmptyFilter() {
        return StringUtils.isBlank(this.filter);
    }

    public String gerFilterDescription() {
        return isEmptyFilter() ? getDateFilterDescription()
                : ("Filter: " + getFilter() + " and " + getDateFilterDescription());
    }

    public String getDateFilterDescription() {
        return ("Start Date: " + CalendarConverter.localDateInString(startDateFilter) + " and End Date: "
                + CalendarConverter.localDateInString(endDateFilter));
    }

    public List<Warehouse> getWarehouses() {
        return warehouses;
    }

    public void setWarehouses(List<Warehouse> warehouses) {
        this.warehouses = warehouses;
    }
}
