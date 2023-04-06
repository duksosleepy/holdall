package com.xor.holdall.endpoint.dashboard;

import dev.hilla.Nonnull;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class DayWiseSalesOrdersData implements Comparable<DayWiseSalesOrdersData>, Serializable {

    @NotNull
    @Nonnull
    private LocalDate day;

    @NotNull
    @Nonnull
    private int noOfOrders = 0;

    @NotNull
    @Nonnull
    private Double customerSale = 0d;

    @NotNull
    @Nonnull
    private Double companyAccountSale = 0d;

    @NotNull
    @Nonnull
    private Double companyShare = 0d;

    public DayWiseSalesOrdersData() {
    }

    public DayWiseSalesOrdersData(LocalDate day, Double customerSale,
            Double companyAccountSale, Double companyShare, int noOfOrders) {
        this.day = day;
        this.customerSale = customerSale;
        this.companyAccountSale = companyAccountSale;
        this.companyShare = companyShare;
        this.noOfOrders = noOfOrders;
    }

    public LocalDate getDay() {
        return this.day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public Double getCompanyAccountSale() {
        return this.companyAccountSale;
    }

    public void setCompanyAccountSale(Double companyAccountSale) {
        this.companyAccountSale = companyAccountSale;
    }

    public Double getCustomerSale() {
        return this.customerSale;
    }

    public void setCustomerSale(Double customerSale) {
        this.customerSale = customerSale;
    }

    public Double getCompanyShare() {
        return this.companyShare;
    }

    public void setCompanyShare(Double companyShare) {
        this.companyShare = companyShare;
    }

    public int getNoOfOrders() {
        return this.noOfOrders;
    }

    public void setNoOfOrders(int noOfOrders) {
        this.noOfOrders = noOfOrders;
    }

    @Override
    public int compareTo(DayWiseSalesOrdersData o) {
        if (Objects.isNull(this.getDay())) {
            return -1;
        }

        if (Objects.isNull(o.getDay())) {
            return 1;
        }

        if (this.day.isEqual(o.getDay())) {
            return 0;
        } else if (this.day.isAfter(o.getDay())) {
            return 1;
        } else if (this.day.isBefore(o.getDay())) {
            return -1;
        } else {
            return 0;
        }
    }

}
