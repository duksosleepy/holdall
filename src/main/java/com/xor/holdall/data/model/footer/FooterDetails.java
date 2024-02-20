package com.xor.holdall.data.model.footer;


import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.OneToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"creationDate"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class FooterDetails extends AuditableEntity {

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String descriptionText;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String descriptionTextVn;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String address;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String addressVn;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String email;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String tel;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String workingHours;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String workingHoursVn;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String socialLinkIG;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String socialLinkFB;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String socialLinkYT;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String socialLinkTikTok;

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String socialLinkLinkedIn;

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String copyrightNotice;

    @Nonnull
    public String getDescriptionText() {
        return descriptionText;
    }

    public void setDescriptionText(@Nonnull String descriptionText) {
        this.descriptionText = descriptionText;
    }

    @Nonnull
    public String getDescriptionTextVn() {
        return descriptionTextVn;
    }

    public void setDescriptionTextVn(@Nonnull String descriptionTextVn) {
        this.descriptionTextVn = descriptionTextVn;
    }

    @Nonnull
    public String getAddress() {
        return address;
    }

    public void setAddress(@Nonnull String address) {
        this.address = address;
    }

    @Nonnull
    public String getAddressVn() {
        return addressVn;
    }

    public void setAddressVn(@Nonnull String addressVn) {
        this.addressVn = addressVn;
    }

    @Nonnull
    public String getEmail() {
        return email;
    }

    public void setEmail(@Nonnull String email) {
        this.email = email;
    }

    @Nonnull
    public String getTel() {
        return tel;
    }

    public void setTel(@Nonnull String tel) {
        this.tel = tel;
    }

    @Nonnull
    public String getWorkingHours() {
        return workingHours;
    }

    public void setWorkingHours(@Nonnull String workingHours) {
        this.workingHours = workingHours;
    }

    @Nonnull
    public String getWorkingHoursVn() {
        return workingHoursVn;
    }

    public void setWorkingHoursVn(@Nonnull String workingHoursVn) {
        this.workingHoursVn = workingHoursVn;
    }

    @Nonnull
    public String getSocialLinkIG() {
        return socialLinkIG;
    }

    public void setSocialLinkIG(@Nonnull String socialLinkIG) {
        this.socialLinkIG = socialLinkIG;
    }

    @Nonnull
    public String getSocialLinkFB() {
        return socialLinkFB;
    }

    public void setSocialLinkFB(@Nonnull String socialLinkFB) {
        this.socialLinkFB = socialLinkFB;
    }

    @Nonnull
    public String getSocialLinkYT() {
        return socialLinkYT;
    }

    public void setSocialLinkYT(@Nonnull String socialLinkYT) {
        this.socialLinkYT = socialLinkYT;
    }

    @Nonnull
    public String getSocialLinkTikTok() {
        return socialLinkTikTok;
    }

    public void setSocialLinkTikTok(@Nonnull String socialLinkTikTok) {
        this.socialLinkTikTok = socialLinkTikTok;
    }

    @Nonnull
    public String getSocialLinkLinkedIn() {
        return socialLinkLinkedIn;
    }

    public void setSocialLinkLinkedIn(@Nonnull String socialLinkLinkedIn) {
        this.socialLinkLinkedIn = socialLinkLinkedIn;
    }

    @Nonnull
    public String getCopyrightNotice() {
        return copyrightNotice;
    }

    public void setCopyrightNotice(@Nonnull String copyrightNotice) {
        this.copyrightNotice = copyrightNotice;
    }
}