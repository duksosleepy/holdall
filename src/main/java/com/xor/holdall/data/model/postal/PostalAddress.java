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
    @Size(min = 0, max = 12, message = "Please enter address title")
    private String addressPhoneNo = "";

    @Nullable
    @NotBlank(message = "Please enter street")
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    private String street = "";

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
        this.ward = toCopy.getWard();
        this.addressTitle = toCopy.getAddressTitle();
        this.street = toCopy.getStreet();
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

    @Nullable
    public String getStreet() {
        return street;
    }

    public void setStreet(@Nullable String street) {
        this.street = street;
    }

    @Nonnull
    public PostalWard getWard() {
        return ward;
    }

    public void setWard(@Nonnull PostalWard ward) {
        this.ward = ward;
    }

    public boolean isEmptyAddress() {
        return StringUtils.isBlank(street);
    }

    public String getAddressLinesSafe() {
        String address = "";
        if (StringUtils.isNotBlank(street)) {
            address += street + ", ";
        }

        return address;
    }

    @Override
    public String toString() {
        if (isEmptyAddress()) {
            return "NA";
        }

        String address = "";

        if (StringUtils.isNotBlank(street)) {
            address += street + ", ";
        }

        address += ward.toString();

        return address;
    }

    @Override
    public int compareTo(PostalAddress o) {
        if (StringUtils.equalsIgnoreCase(getStreet(), o.getStreet())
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