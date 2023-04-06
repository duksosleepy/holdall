package com.xor.holdall.restdataoperations.instamojo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.vaadinstarter.utils.StarterConstants;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstamojoPaymentRequest {
    private String purpose = "";
    private Double amount;
    private String buyerName;
    private String email;
    private String phone;
    private String redirectURL = "";
    private boolean sendEmail = false;
    private boolean sendSMS = false;
    private String webhook = StarterConstants.APP_URL + "instamojo/webhook";
    private boolean allowRepeatedPayments = false;

    @JsonProperty(value = "id", access = Access.WRITE_ONLY)
    private String id;

    @JsonProperty(value = "longurl", access = Access.WRITE_ONLY)
    private String longurl;

    @JsonProperty(value = "created_at", access = Access.WRITE_ONLY)
    private LocalDateTime createdAt;

    @JsonProperty(value = "modified_at", access = Access.WRITE_ONLY)
    private LocalDateTime modifiedAt;

    public InstamojoPaymentRequest() {
    }

    public InstamojoPaymentRequest(SalesOrder order) {
        setPurpose("Payment against order no " + order.getOrderNo());
        setAmount(order.getTotalAmount());
        setBuyerName(order.getCustomer().getName());
        setEmail(order.getCustomer().getUsername());
        setPhone(order.getCustomer().getMobileNo());
    }

    public InstamojoPaymentRequest(SalesOrder order, Double amount) {
        setPurpose("Payment against order no " + order.getOrderNo());
        setAmount(amount);
        setBuyerName(order.getCustomer().getName());
        setEmail(order.getCustomer().getUsername());
        setPhone(order.getCustomer().getMobileNo());
    }

    @JsonProperty("purpose")
    public String getPurpose() {
        return purpose;
    }

    @JsonProperty("purpose")
    public void setPurpose(String value) {
        this.purpose = value;
    }

    @JsonProperty("amount")
    public Double getAmount() {
        return amount;
    }

    @JsonProperty("amount")
    public void setAmount(Double value) {
        this.amount = value;
    }

    @JsonProperty("buyer_name")
    public String getBuyerName() {
        return buyerName;
    }

    @JsonProperty("buyer_name")
    public void setBuyerName(String value) {
        this.buyerName = value;
    }

    @JsonProperty("email")
    public String getEmail() {
        return email;
    }

    @JsonProperty("email")
    public void setEmail(String value) {
        this.email = value;
    }

    @JsonProperty("phone")
    public String getPhone() {
        return phone;
    }

    @JsonProperty("phone")
    public void setPhone(String value) {
        this.phone = value;
    }

    @JsonProperty("redirect_url")
    public String getRedirectURL() {
        return redirectURL;
    }

    @JsonProperty("redirect_url")
    public void setRedirectURL(String value) {
        this.redirectURL = value;
    }

    @JsonProperty("send_email")
    public boolean getSendEmail() {
        return sendEmail;
    }

    @JsonProperty("send_sms")
    public boolean getSendSMS() {
        return sendSMS;
    }

    @JsonProperty("webhook")
    public String getWebhook() {
        return webhook;
    }

    @JsonProperty("webhook")
    public void setWebhook(String value) {
        this.webhook = value;
    }

    @JsonProperty("allow_repeated_payments")
    public boolean getAllowRepeatedPayments() {
        return allowRepeatedPayments;
    }

    public String getLongurl() {
        return this.longurl;
    }

    public void setLongurl(String longurl) {
        this.longurl = longurl;
    }

    public boolean isSendEmail() {
        return this.sendEmail;
    }

    @JsonProperty("send_email")
    public void setSendEmail(boolean value) {
        this.sendEmail = value;
    }

    public boolean isSendSMS() {
        return this.sendSMS;
    }

    @JsonProperty("send_sms")
    public void setSendSMS(boolean value) {
        this.sendSMS = value;
    }

    public boolean isAllowRepeatedPayments() {
        return this.allowRepeatedPayments;
    }

    @JsonProperty("allow_repeated_payments")
    public void setAllowRepeatedPayments(boolean value) {
        this.allowRepeatedPayments = value;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return this.modifiedAt;
    }

    public void setModifiedAt(LocalDateTime modifiedAt) {
        this.modifiedAt = modifiedAt;
    }
}
