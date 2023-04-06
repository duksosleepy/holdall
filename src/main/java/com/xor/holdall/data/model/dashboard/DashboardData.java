package com.xor.holdall.data.model.dashboard;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.endpoint.dashboard.DayWiseSalesOrdersData;
import com.xor.holdall.endpoint.dashboard.StateWiseSalesOrderData;
import dev.hilla.Nonnull;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;
import java.util.SortedSet;

public class DashboardData extends AbstractEntity {
    @NotNull
    @Nonnull
    private int month;

    @NotNull
    @Nonnull
    private int year;

    @NotNull
    @Nonnull
    private Double totalCompanySales;

    @NotNull
    @Nonnull
    private Double totalCustomerSales;

    @NotNull
    @Nonnull
    private Double totalRMSales;

    @NotNull
    @Nonnull
    private Double totalStockValue;

    @NotNull
    @Nonnull
    private int totalOrders;

    @NotNull
    @Nonnull
    private int totalCustomers;

    @NotNull
    @Nonnull
    @ManyToMany
    @JoinTable(name = "dasboard_data_top_selling_products", joinColumns = @JoinColumn(name = "dashboard_data_id"), inverseJoinColumns = @JoinColumn(name = "product_id"))
    private List<@Nonnull Product> topSellingProducts;

    @NotNull
    @Nonnull
    @OneToMany
    @JoinColumn(name = "dashboard_data_id")
    @OrderBy("day")
    private SortedSet<@Nonnull DayWiseSalesOrdersData> dayWiseSalesData;

    @NotNull
    @Nonnull
    private Double totalDealerSale;

    @NotNull
    @Nonnull
    private Double totalRetailerSale;

    @NotNull
    @Nonnull
    private Double totalEmployeeSales;

    @NotNull
    @Nonnull
    private Double totalOtherSales;

    @NotNull
    @Nonnull
    @OneToMany
    @JoinColumn(name = "dashboard_data_id")
    @OrderBy("totoalValue")
    private SortedSet<@Nonnull StateWiseSalesOrderData> stateWiseSalesOrderData;

    @NotNull
    @Nonnull
    private LocalDateTime lastUpdated;

    public int getMonth() {
        return this.month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return this.year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public Double getTotalCompanySales() {
        return this.totalCompanySales;
    }

    public void setTotalCompanySales(Double totalCompanySales) {
        this.totalCompanySales = totalCompanySales;
    }

    public Double getTotalCustomerSales() {
        return this.totalCustomerSales;
    }

    public void setTotalCustomerSales(Double totalCustomerSales) {
        this.totalCustomerSales = totalCustomerSales;
    }

    public Double getTotalRMSales() {
        return this.totalRMSales;
    }

    public void setTotalRMSales(Double totalRMSales) {
        this.totalRMSales = totalRMSales;
    }

    public Double getTotalStockValue() {
        return this.totalStockValue;
    }

    public void setTotalStockValue(Double totalStockValue) {
        this.totalStockValue = totalStockValue;
    }

    public int getTotalOrders() {
        return this.totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public int getTotalCustomers() {
        return this.totalCustomers;
    }

    public void setTotalCustomers(int totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public List<Product> getTopSellingProducts() {
        return this.topSellingProducts;
    }

    public void setTopSellingProducts(List<Product> topSellingProducts) {
        this.topSellingProducts = topSellingProducts;
    }

    public SortedSet<DayWiseSalesOrdersData> getDayWiseSalesData() {
        return this.dayWiseSalesData;
    }

    public void setDayWiseSalesData(SortedSet<DayWiseSalesOrdersData> dayWiseSalesData) {
        this.dayWiseSalesData = dayWiseSalesData;
    }

    public Double getTotalDealerSale() {
        return this.totalDealerSale;
    }

    public void setTotalDealerSale(Double totalDealerSale) {
        this.totalDealerSale = totalDealerSale;
    }

    public Double getTotalRetailerSale() {
        return this.totalRetailerSale;
    }

    public void setTotalRetailerSale(Double totalRetailerSale) {
        this.totalRetailerSale = totalRetailerSale;
    }

    public Double getTotalEmployeeSales() {
        return this.totalEmployeeSales;
    }

    public void setTotalEmployeeSales(Double totalEmployeeSales) {
        this.totalEmployeeSales = totalEmployeeSales;
    }

    public Double getTotalOtherSales() {
        return this.totalOtherSales;
    }

    public void setTotalOtherSales(Double totalOtherSales) {
        this.totalOtherSales = totalOtherSales;
    }

    public SortedSet<StateWiseSalesOrderData> getStateWiseSalesOrderData() {
        return this.stateWiseSalesOrderData;
    }

    public void setStateWiseSalesOrderData(SortedSet<StateWiseSalesOrderData> stateWiseSalesOrderData) {
        this.stateWiseSalesOrderData = stateWiseSalesOrderData;
    }

    public LocalDateTime getLastUpdated() {
        return this.lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
