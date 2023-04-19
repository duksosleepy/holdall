package com.xor.holdall.data.model.postal;

import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.springboot.rest.JsonDataView;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Objects;

/**
 * @author Shantanu A Bhosale<shantanubhosale@xorsoftwares.com>
 */

@Embeddable
public class PostalAddress implements Serializable, Comparable<PostalAddress> {

    private static final long serialVersionUID = 6417319148209452937L;

    @JsonView(JsonDataView.Public.class)
    @Column(nullable = false)
    private String addressAttention = "";

    @JsonView(JsonDataView.Public.class)
    @Column(nullable = false)
    @Size(min = 0, max = 1500, message = "Please enter address title")
    private String addressTitle = "";

    @Nonnull
    @Column(nullable = false)
    @Size(min = 0, max = 1500, message = "Please enter address title")
    private String addressPhoneNo = "";

    @Nonnull
    @NotBlank(message = "Please enter address line 1")
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    @Size(min = 0, max = 1500, message = "Invalid Address Line 1: minLength 0 maxLength 1500")
    private String addressLine1 = "";

    @Nonnull
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    @Size(min = 0, max = 1500, message = "Invalid Address Line 2: minLength 0 maxLength 1500")
    private String addressLine2 = "";

    @Nullable
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    private String landmark = "";

    @NotBlank(message = "Please enter city")
    private String city = "";

    @Nonnull
    @NotNull(message = "Please select state")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PostalState state = null;

    @Nonnull
    @NotBlank(message = "Please enter pin")
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    @Size(min = 0, max = 6, message = "Invalid Postal Code: minLength 0 maxLength 6")
    private String pin = "";

    public PostalAddress() {
    }

    public PostalAddress(PostalAddress toCopy) {
        this.addressAttention = toCopy.getAddressAttention();
        this.addressPhoneNo = toCopy.getAddressPhoneNo();
        this.addressLine1 = toCopy.getAddressLine1();
        this.addressLine2 = toCopy.getAddressLine2();
        this.pin = toCopy.getPin();
        this.city = toCopy.getCity();
        this.state = toCopy.getState();
        this.landmark = toCopy.getLandmark();
        this.addressTitle = toCopy.getAddressTitle();
        if (StringUtils.isBlank(addressTitle)) {
            addressTitle = "Other";
        }
    }

    public String getAddressAttention() {
        return this.addressAttention;
    }

    public void setAddressAttention(String addressAttention) {
        this.addressAttention = addressAttention;
    }

    public String getAddressTitle() {
        return this.addressTitle;
    }

    public void setAddressTitle(String addressTitle) {
        this.addressTitle = addressTitle;
    }

    public String getAddressPhoneNo() {
        return this.addressPhoneNo;
    }

    public void setAddressPhoneNo(String addressPhoneNo) {
        this.addressPhoneNo = addressPhoneNo;
    }

    public String getAddressPhoneNoSafe() {
        if (StringUtils.isBlank(this.addressPhoneNo)) {
            return "-";
        }
        return this.addressPhoneNo;
    }

    public String getAddressPhoneNoSafe(String alternateText) {
        if (StringUtils.isBlank(this.addressPhoneNo)) {
            return StringUtils.isBlank(alternateText) ? "-" : alternateText;
        }
        return this.addressPhoneNo;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getLandmark() {
        return this.landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    public String getCity() {
        return this.city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public PostalState getState() {
        return this.state;
    }

    public void setState(PostalState state) {
        this.state = state;
    }

    public boolean isEmptyAddress() {
        if (addressLine1 != null && !addressLine1.isEmpty()) {
            return false;
        }

        if (addressLine2 != null && !addressLine2.isEmpty()) {
            return false;
        }

        if (pin != null && !pin.isEmpty()) {
            return false;
        }

        if (city != null) {
            return false;
        }

        return true;
    }

    public String getAddressLinesSafe() {
        String address = "";
        if (StringUtils.isNotBlank(addressLine1)) {
            address += addressLine1 + ", ";
        }

        if (StringUtils.isNotBlank(addressLine2)) {
            address += addressLine2;
        }

        return address;
    }

    @Override
    public String toString() {
        if (isEmptyAddress()) {
            return "NA";
        }

        String address = "";

        if (StringUtils.isNotBlank(addressAttention)) {
            address += addressAttention + "\n";
        }

        if (StringUtils.isNotBlank(addressLine1)) {
            address += addressLine1 + ", ";
        }

        if (StringUtils.isNotBlank(addressLine2)) {
            address += addressLine2 + ", ";
        }

        if (StringUtils.isNotBlank(landmark)) {
            address += landmark + ", ";
        }

        if (StringUtils.isNotBlank(pin)) {
            address += pin + ", ";
        }

        if (StringUtils.isNotBlank(city)) {
            address += city;
        }

        if (Objects.nonNull(state)) {
            address += ", " + state.getDisplayName();
        }

        if (StringUtils.isNotBlank(addressPhoneNo)) {
            address += "\n" + addressPhoneNo;
        }

        return address;
    }

    @Override
    public int compareTo(PostalAddress o) {
        if (StringUtils.equalsIgnoreCase(getAddressLine1(), o.getAddressLine1())
                && StringUtils.equalsIgnoreCase(getAddressLine2(), o.getAddressLine2())
                && StringUtils.equalsIgnoreCase(getLandmark(), o.getLandmark())
                && StringUtils.equalsIgnoreCase(getPin(), o.getPin()) && Objects.equals(getCity(), o.getCity())
                && Objects.equals(getState(), o.getState())) {
            return 0;
        }
        return 1;
    }
}