package com.xor.holdall.data.service.warehouse;

import com.xor.holdall.data.model.settings.PaymentMethod;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionChannel;
import com.xor.holdall.data.model.warehouse.WarehouseTransactionType;

import java.time.LocalDateTime;
import java.util.List;

public class WarehouseTransactionFilters {
    private List<Warehouse> warehouses;
    private WarehouseTransactionType transactionType;
    private WarehouseTransactionChannel transactionChannel;
    private PaymentMethod transactionMode;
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

    public WarehouseTransactionChannel getTransactionChannel() {
        return transactionChannel;
    }

    public void setTransactionChannel(WarehouseTransactionChannel transactionChannel) {
        this.transactionChannel = transactionChannel;
    }

    public PaymentMethod getTransactionMode() {
        return transactionMode;
    }

    public void setTransactionMode(PaymentMethod transactionMode) {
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
