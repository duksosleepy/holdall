package com.xor.holdall.data.service.warehouse;

import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionMode;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;

import java.time.LocalDateTime;
import java.util.List;

public class WarehouseTransactionFilters {
    private List<Warehouse> warehouses;
    private WarehouseTransactionType transactionType;
    private WarehouseTransactionMode transactionMode;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    public List<Warehouse> getWarehouses() {
        return warehouses;
    }

    public void setWarehouses(List<Warehouse> warehouses) {
        this.warehouses = warehouses;
    }

    public WarehouseTransactionType getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(WarehouseTransactionType transactionType) {
        this.transactionType = transactionType;
    }

    public WarehouseTransactionMode getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(WarehouseTransactionMode transactionMode) {
        this.transactionMode = transactionMode;
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
}
