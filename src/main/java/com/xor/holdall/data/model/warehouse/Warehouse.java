package com.xor.holdall.data.model.warehouse;

import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "warehouseId"}, defaultSortProperties = {
        "name"}, defaultSortDirection = Direction.DESC)
public class Warehouse extends AbstractEntity {
    private String name;

    @NotNull
    @Column(nullable = false)
    @Size(min = 0, max = 1500, message = "Please enter address title")
    private String addressPhoneNo = "";

    @NotNull
    @NotBlank(message = "Please enter address line 1")
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    @Size(min = 0, max = 1500, message = "Invalid Address Line 1: minLength 0 maxLength 1500")
    private String addressLine1 = "";

    @NotNull
    @JsonView(JsonDataView.Public.class)
    @Column(nullable = true)
    @Size(min = 0, max = 1500, message = "Invalid Address Line 2: minLength 0 maxLength 1500")
    private String addressLine2 = "";

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Nonnull
    public String getAddressPhoneNo() {
        return addressPhoneNo;
    }

    public void setAddressPhoneNo(@Nonnull String addressPhoneNo) {
        this.addressPhoneNo = addressPhoneNo;
    }

    @Nonnull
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

    public String getFullAddress() {
        if (!StringUtils.isNotBlank(addressPhoneNo) && !StringUtils.isNotBlank(addressLine1) && !StringUtils.isNotBlank(addressLine2)) {
            return "NA";
        }

        String address = "";

        if (StringUtils.isNotBlank(addressLine1)) {
            address += addressLine1 + ", ";
        }

        if (StringUtils.isNotBlank(addressLine2)) {
            address += addressLine2 + ", ";
        }

        if (StringUtils.isNotBlank(addressPhoneNo)) {
            address += ", " + addressPhoneNo;
        }

        return address;
    }
}