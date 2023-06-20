package com.xor.holdall.endpoint.dashboard;

import dev.hilla.Nonnull;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

public class DayWiseTransactionData implements Comparable<DayWiseTransactionData>, Serializable {

    @NotNull
    @Nonnull
    private LocalDate day;

    @NotNull
    @Nonnull
    private double totalCredit = 0d;

    @NotNull
    @Nonnull
    private double totalDebit = 0d;

    public DayWiseTransactionData() {
    }

    public DayWiseTransactionData(@Nonnull LocalDate day, @Nonnull double totalCredit, @Nonnull double totalDebit) {
        this.day = day;
        this.totalCredit = totalCredit;
        this.totalDebit = totalDebit;
    }

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public double getTotalCredit() {
        return totalCredit;
    }

    public void setTotalCredit(double totalCredit) {
        this.totalCredit = totalCredit;
    }

    public double getTotalDebit() {
        return totalDebit;
    }

    public void setTotalDebit(double totalDebit) {
        this.totalDebit = totalDebit;
    }

    @Override
    public int compareTo(DayWiseTransactionData o) {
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
