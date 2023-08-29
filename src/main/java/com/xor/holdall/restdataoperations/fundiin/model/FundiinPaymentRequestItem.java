package com.xor.holdall.restdataoperations.fundiin.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FundiinPaymentRequestItem {
    private String id;
    private String productID;
    private String productName;
    private long quantity;
    private long price;
    private long totalAmount;
    private long purchaseAmount;
    private String currency;

    @JsonProperty("id")
    public String getID() {
        return id;
    }

    @JsonProperty("id")
    public void setID(String value) {
        this.id = value;
    }

    @JsonProperty("productId")
    public String getProductID() {
        return productID;
    }

    @JsonProperty("productId")
    public void setProductID(String value) {
        this.productID = value;
    }

    @JsonProperty("productName")
    public String getProductName() {
        return productName;
    }

    @JsonProperty("productName")
    public void setProductName(String value) {
        this.productName = value;
    }

    @JsonProperty("quantity")
    public long getQuantity() {
        return quantity;
    }

    @JsonProperty("quantity")
    public void setQuantity(long value) {
        this.quantity = value;
    }

    @JsonProperty("price")
    public long getPrice() {
        return price;
    }

    @JsonProperty("price")
    public void setPrice(long value) {
        this.price = value;
    }

    @JsonProperty("totalAmount")
    public long getTotalAmount() {
        return totalAmount;
    }

    @JsonProperty("totalAmount")
    public void setTotalAmount(long value) {
        this.totalAmount = value;
    }

    @JsonProperty("purchaseAmount")
    public long getPurchaseAmount() {
        return purchaseAmount;
    }

    @JsonProperty("purchaseAmount")
    public void setPurchaseAmount(long value) {
        this.purchaseAmount = value;
    }

    @JsonProperty("currency")
    public String getCurrency() {
        return currency;
    }

    @JsonProperty("currency")
    public void setCurrency(String value) {
        this.currency = value;
    }
}