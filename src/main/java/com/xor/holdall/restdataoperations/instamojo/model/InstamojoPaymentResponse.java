package com.xor.holdall.restdataoperations.instamojo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstamojoPaymentResponse {
    private String id;
    private String title;
    private String paymentType;
    private Boolean status;
    private Object link;
    private Object product;
    private String seller;
    private String currency;
    private Double amount;
    private String payout;
    private Double fees;
    private Double totalTaxes;
    private Object[] cases;
    private Object affiliateID;
    private String affiliateCommission;
    private String instrumentType;
    private String billingInstrument;
    private Object failure;
    private String resourceURI;

    @JsonProperty("id")
    public String getID() {
        return id;
    }

    @JsonProperty("id")
    public void setID(String value) {
        this.id = value;
    }

    @JsonProperty("title")
    public String getTitle() {
        return title;
    }

    @JsonProperty("title")
    public void setTitle(String value) {
        this.title = value;
    }

    @JsonProperty("payment_type")
    public String getPaymentType() {
        return paymentType;
    }

    @JsonProperty("payment_type")
    public void setPaymentType(String value) {
        this.paymentType = value;
    }

    @JsonProperty("status")
    public Boolean getStatus() {
        return status;
    }

    @JsonProperty("status")
    public void setStatus(Boolean value) {
        this.status = value;
    }

    @JsonProperty("link")
    public Object getLink() {
        return link;
    }

    @JsonProperty("link")
    public void setLink(Object value) {
        this.link = value;
    }

    @JsonProperty("product")
    public Object getProduct() {
        return product;
    }

    @JsonProperty("product")
    public void setProduct(Object value) {
        this.product = value;
    }

    @JsonProperty("seller")
    public String getSeller() {
        return seller;
    }

    @JsonProperty("seller")
    public void setSeller(String value) {
        this.seller = value;
    }

    @JsonProperty("currency")
    public String getCurrency() {
        return currency;
    }

    @JsonProperty("currency")
    public void setCurrency(String value) {
        this.currency = value;
    }

    @JsonProperty("amount")
    public Double getAmount() {
        return amount;
    }

    @JsonProperty("amount")
    public void setAmount(Double value) {
        this.amount = value;
    }

    @JsonProperty("payout")
    public String getPayout() {
        return payout;
    }

    @JsonProperty("payout")
    public void setPayout(String value) {
        this.payout = value;
    }

    @JsonProperty("fees")
    public Double getFees() {
        return fees;
    }

    @JsonProperty("fees")
    public void setFees(Double value) {
        this.fees = value;
    }

    @JsonProperty("total_taxes")
    public Double getTotalTaxes() {
        return totalTaxes;
    }

    @JsonProperty("total_taxes")
    public void setTotalTaxes(Double value) {
        this.totalTaxes = value;
    }

    @JsonProperty("cases")
    public Object[] getCases() {
        return cases;
    }

    @JsonProperty("cases")
    public void setCases(Object[] value) {
        this.cases = value;
    }

    @JsonProperty("affiliate_id")
    public Object getAffiliateID() {
        return affiliateID;
    }

    @JsonProperty("affiliate_id")
    public void setAffiliateID(Object value) {
        this.affiliateID = value;
    }

    @JsonProperty("affiliate_commission")
    public String getAffiliateCommission() {
        return affiliateCommission;
    }

    @JsonProperty("affiliate_commission")
    public void setAffiliateCommission(String value) {
        this.affiliateCommission = value;
    }

    @JsonProperty("instrument_type")
    public String getInstrumentType() {
        return instrumentType;
    }

    @JsonProperty("instrument_type")
    public void setInstrumentType(String value) {
        this.instrumentType = value;
    }

    @JsonProperty("billing_instrument")
    public String getBillingInstrument() {
        return billingInstrument;
    }

    @JsonProperty("billing_instrument")
    public void setBillingInstrument(String value) {
        this.billingInstrument = value;
    }

    @JsonProperty("failure")
    public Object getFailure() {
        return failure;
    }

    @JsonProperty("failure")
    public void setFailure(Object value) {
        this.failure = value;
    }

    @JsonProperty("resource_uri")
    public String getResourceURI() {
        return resourceURI;
    }

    @JsonProperty("resource_uri")
    public void setResourceURI(String value) {
        this.resourceURI = value;
    }
}
