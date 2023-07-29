package com.xor.holdall.endpoint.dashboard;

import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;

public class WarehouseRevenueData {

    @Nonnull
    Warehouse warehouse;

    double totalRevenue;

    double onlineRevenue;

    double offlineRevenue;

    double totalOrdersOnline;

    double totalInvoicesOffline;

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }

    public double getOnlineRevenue() {
        return onlineRevenue;
    }

    public void setOnlineRevenue(double onlineRevenue) {
        this.onlineRevenue = onlineRevenue;
    }

    public double getOfflineRevenue() {
        return offlineRevenue;
    }

    public void setOfflineRevenue(double offlineRevenue) {
        this.offlineRevenue = offlineRevenue;
    }

    public double getTotalOrdersOnline() {
        return totalOrdersOnline;
    }

    public void setTotalOrdersOnline(double totalOrdersOnline) {
        this.totalOrdersOnline = totalOrdersOnline;
    }

    public double getTotalInvoicesOffline() {
        return totalInvoicesOffline;
    }

    public void setTotalInvoicesOffline(double totalInvoicesOffline) {
        this.totalInvoicesOffline = totalInvoicesOffline;
    }
}
