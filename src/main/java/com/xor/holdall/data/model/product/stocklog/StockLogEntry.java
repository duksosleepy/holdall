package com.xor.holdall.data.model.product.stocklog;

import javax.persistence.Embeddable;
import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
public class StockLogEntry implements Serializable {

    private String orderNo;

    private Double availableStock;

    private Double commitedStock;

    private Double soldStock;

    private Double orderQuantity;

    private String orderStatus;

    private Double updatedAvailableQuantity;

    private Double updatedCommitedQuantity;

    private Double updatedSoldQuantity;

    private LocalDateTime logDate = LocalDateTime.now();

    private String byUser;

    private String methodName;

    public String getOrderNo() {
        return this.orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Double getAvailableStock() {
        return this.availableStock;
    }

    public void setAvailableStock(Double availableStock) {
        this.availableStock = availableStock;
    }

    public Double getCommitedStock() {
        return this.commitedStock;
    }

    public void setCommitedStock(Double commitedStock) {
        this.commitedStock = commitedStock;
    }

    public Double getSoldStock() {
        return this.soldStock;
    }

    public void setSoldStock(Double soldStock) {
        this.soldStock = soldStock;
    }

    public Double getOrderQuantity() {
        return this.orderQuantity;
    }

    public void setOrderQuantity(Double orderQuantity) {
        this.orderQuantity = orderQuantity;
    }

    public String getOrderStatus() {
        return this.orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public Double getUpdatedAvailableQuantity() {
        return this.updatedAvailableQuantity;
    }

    public void setUpdatedAvailableQuantity(Double updatedAvailableQuantity) {
        this.updatedAvailableQuantity = updatedAvailableQuantity;
    }

    public Double getUpdatedCommitedQuantity() {
        return this.updatedCommitedQuantity;
    }

    public void setUpdatedCommitedQuantity(Double updatedCommitedQuantity) {
        this.updatedCommitedQuantity = updatedCommitedQuantity;
    }

    public Double getUpdatedSoldQuantity() {
        return this.updatedSoldQuantity;
    }

    public void setUpdatedSoldQuantity(Double updatedSoldQuantity) {
        this.updatedSoldQuantity = updatedSoldQuantity;
    }

    public LocalDateTime getLogDate() {
        return this.logDate;
    }

    public void setLogDate(LocalDateTime logDate) {
        this.logDate = logDate;
    }

    public String getByUser() {
        return this.byUser;
    }

    public void setByUser(String byUser) {
        this.byUser = byUser;
    }

    public String getMethodName() {
        return this.methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }
}
