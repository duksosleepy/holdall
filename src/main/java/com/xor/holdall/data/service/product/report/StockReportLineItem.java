package com.xor.holdall.data.service.product.report;

import java.io.Serializable;

public class StockReportLineItem implements Serializable {
    double opening;
    double totalSold;
    double totalStockInHand;
    double totalCommitted;
    double totalStockDamaged;
    double totalStockMissing;
    double totalReturned;
    double totalTransferred;

    private Long productId;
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

    public double getTotalCommitted() {
        return totalCommitted;
    }

    public void setTotalCommitted(double totalCommitted) {
        this.totalCommitted = totalCommitted;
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

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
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

    public double getTotalTransferred() {
        return totalTransferred;
    }

    public void setTotalTransferred(double totalTransferred) {
        this.totalTransferred = totalTransferred;
    }
}
