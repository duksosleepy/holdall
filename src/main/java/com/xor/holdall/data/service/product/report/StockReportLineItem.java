package com.xor.holdall.data.service.product.report;

import java.io.Serializable;

public class StockReportLineItem implements Serializable {
    double totalSold;
    double totalStockInHand;
    double totalStockDamaged;
    double totalStockMissing;
    double totalReturned;
    double opening;
    private String productName;
    private String productSku;
    private double totalAvailableForSale;

    public double getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(double totalSold) {
        this.totalSold = totalSold;
    }

    public double getTotalStockInHand() {
        return totalStockInHand;
    }

    public void setTotalStockInHand(double totalStockInHand) {
        this.totalStockInHand = totalStockInHand;
    }

    public double getTotalStockDamaged() {
        return totalStockDamaged;
    }

    public void setTotalStockDamaged(double totalStockDamaged) {
        this.totalStockDamaged = totalStockDamaged;
    }

    public double getTotalStockMissing() {
        return totalStockMissing;
    }

    public void setTotalStockMissing(double totalStockMissing) {
        this.totalStockMissing = totalStockMissing;
    }

    public double getOpening() {
        return opening;
    }

    public void setOpening(double opening) {
        this.opening = opening;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public void setProductSku(String productSku) {
        this.productSku = productSku;
    }

    public double getTotalAvailableForSale() {
        return totalAvailableForSale;
    }

    public void setTotalAvailableForSale(double totalAvailableForSale) {
        this.totalAvailableForSale = totalAvailableForSale;
    }

    public double getTotalReturned() {
        return totalReturned;
    }

    public void setTotalReturned(double totalReturned) {
        this.totalReturned = totalReturned;
    }
}
