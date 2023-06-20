package com.xor.holdall.data.model.postal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

/**
 * @author Shantanu A Bhosale<shantanubhosale@xorsoftwares.com>
 */

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"customerName"},
        defaultSortProperties = {"customerName"}, defaultSortDirection = Sort.Direction.ASC)
@JsonIgnoreProperties(value = {"organization", "approvalStatus"})
public class PostalAddress extends AbstractEntity implements Comparable<PostalAddress> {

    private static final long serialVersionUID = 6417319148209452937L;

    private String customerName;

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

    @Nonnull
    @NotNull(message = "Please select ward")
    @ManyToOne
    @JoinColumn(name = "ward_id")
    private PostalWard ward;

    @Transient
    @JsonProperty("addressAsString")
    private String addressAsString = "";

    public PostalAddress() {
    }

    public PostalAddress(PostalAddress toCopy) {
        this.customerName = toCopy.getCustomerName();
        this.addressPhoneNo = toCopy.getAddressPhoneNo();
        this.addressLine1 = toCopy.getAddressLine1();
        this.addressLine2 = toCopy.getAddressLine2();
        this.ward = toCopy.getWard();
        this.landmark = toCopy.getLandmark();
        this.addressTitle = toCopy.getAddressTitle();
        if (StringUtils.isBlank(addressTitle)) {
            addressTitle = "Other";
        }
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAddressTitle() {
        return this.addressTitle;
    }

    public void setAddressTitle(String addressTitle) {
        this.addressTitle = addressTitle;
    }

    @Nonnull
    public String getAddressPhoneNo() {
        return this.addressPhoneNo;
    }

    public void setAddressPhoneNo(@Nonnull String addressPhoneNo) {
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

    public void setAddressLine1(@Nonnull String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    @Nonnull
    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(@Nonnull String addressLine2) {
        this.addressLine2 = addressLine2;
    }

    @Nullable
    public String getLandmark() {
        return this.landmark;
    }

    public void setLandmark(@Nullable String landmark) {
        this.landmark = landmark;
    }

    @Nonnull
    public PostalWard getWard() {
        return ward;
    }

    public void setWard(@Nonnull PostalWard ward) {
        this.ward = ward;
    }

    public boolean isEmptyAddress() {
        if (StringUtils.isNotBlank(addressLine1)) {
            return false;
        }

        if (StringUtils.isNotBlank(addressLine2)) {
            return false;
        }

        return false;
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

        if (StringUtils.isNotBlank(addressLine1)) {
            address += addressLine1 + ", ";
        }

        if (StringUtils.isNotBlank(addressLine2)) {
            address += addressLine2 + ", ";
        }

        if (StringUtils.isNotBlank(landmark)) {
            address += landmark + ", ";
        }

        address += ward.toString();

//        if (StringUtils.isNotBlank(addressPhoneNo)) {
//            address += ", \n" + addressPhoneNo;
//        }

        return address;
    }

    @Override
    public int compareTo(PostalAddress o) {
        if (StringUtils.equalsIgnoreCase(getAddressLine1(), o.getAddressLine1())
                && StringUtils.equalsIgnoreCase(getAddressLine2(), o.getAddressLine2())
                && StringUtils.equalsIgnoreCase(getLandmark(), o.getLandmark())
                && Objects.equals(getWard().getId(), o.getWard().getId())) {
            return 0;
        }

        return 1;
    }

    public String getAddressAsString() {
        return toString();
    }

    public void setAddressAsString(String addressAsString) {
        this.addressAsString = addressAsString;
    }
}