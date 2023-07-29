package com.xor.holdall.data.model.purchase;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.SalesOrderUtils;
import org.springframework.data.domain.Sort;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"companyName", "contactPersonName", "contactPersonEmail", "contactPersonMobile"}, defaultSortProperties = {
        "companyName"}, defaultSortDirection = Sort.Direction.DESC)
public class Vendor extends AuditableEntity {

    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String companyName;

    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String contactPersonName;

    @NotBlank
    @Column(columnDefinition = "text default ''")
    @Size(min = 1, max = 400)
    private String contactPersonEmail;

    @NotBlank
    @Column(columnDefinition = "text default ''")
    @Size(min = 1, max = 14)
    private String contactPersonMobile;

    @Transient
    private String totalPurchaseAmountFormatted;

    @Transient
    private long noOfInwards;

    @Transient
    @JsonProperty("contactDetails")
    private String contactDetails;

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String vendorName) {
        this.companyName = vendorName;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getContactPersonEmail() {
        return contactPersonEmail;
    }

    public void setContactPersonEmail(String contactPersonEmail) {
        this.contactPersonEmail = contactPersonEmail;
    }

    public String getContactPersonMobile() {
        return contactPersonMobile;
    }

    public void setContactPersonMobile(String contactPersonMobile) {
        this.contactPersonMobile = contactPersonMobile;
    }

    public String getTotalPurchaseAmountFormatted() {
        return EComAppUtils.calculateTotalPurchaseAmountForVendor(this);
    }

    public long getNoOfInwards() {
        return EComAppUtils.getNoOfInwardsForVendor(this);
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }

    public String getContactDetails() {
        return contactPersonName + ", " + contactPersonEmail + ", " + contactPersonMobile;
    }
}