package com.xor.holdall.data.model.user.customer;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.validation.GWNoDuplication;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"firstName", "username",
        "mobileNo"}, defaultSortProperties = {
        "firstName"}, defaultSortDirection = Direction.ASC)
@Inheritance(strategy = InheritanceType.JOINED)
public class Customer extends AuditableEntity {

    @Nonnull
    @Column(name = "customer_name_title", nullable = false)
    @JsonView({JsonDataView.Public.class, JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String nameTitle = "";

    @Nonnull
    @NotBlank(message = "Please enter valid name")
    @Column(name = "customer_first_name", nullable = false)
    @JsonView({JsonDataView.Public.class, JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String firstName = "";

    @Nonnull
    @NotBlank(message = "Please enter valid name")
    @Column(name = "customer_last_name", nullable = false)
    @JsonView({JsonDataView.Public.class, JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String lastName = "";

    @Nonnull
    @NotBlank(message = "Please enter valid mobile no")
    @Column(nullable = false)
    @JsonView({JsonDataView.Public.class, JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String mobileNo = "";

    @Nonnull
    @NotBlank(message = "Please enter valid email")
    @Column(name = "customer_email", nullable = false, unique = true)
    @GWNoDuplication(message = "Username already taken")
    @JsonView({JsonDataView.Public.class, JsonDataView.CompleteData.class, JsonDataView.MinimalData.class})
    private String email = "";

    @ManyToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinTable(name = "customer_shipping_addresses", joinColumns = {@JoinColumn(name = "customer_id")})
    private Set<PostalAddress> shippingAddresses = new HashSet<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "billing_address_id")
    private PostalAddress billingAddress;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "parent_business_id")
    @JsonView({JsonDataView.CompleteData.class})
    private Business parentBusiness;

    private boolean passwordExpired = false;

    @Nullable
    private LocalDate birthDate;

    @Nullable
    @Enumerated(EnumType.ORDINAL)
    private CustomerGender gender;


    @Nullable
    @OneToOne
    @JoinColumn(name = "user_accoount_id")
    private AppUser userAccount;

    @Transient
    @JsonProperty("fullName")
    private String fullName;

    @Transient
    @JsonProperty("loyaltyPoints")
    private double loyaltyPoints;

    @Transient
    @JsonProperty("loyaltyPointsRounded")
    private String loyaltyPointsRounded;

    @Nonnull
    public String getNameTitle() {
        return nameTitle;
    }

    public void setNameTitle(@Nonnull String nameTitle) {
        this.nameTitle = nameTitle;
    }

    @Nonnull
    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(@Nonnull String firstName) {
        this.firstName = firstName;
    }

    @Nonnull
    public String getLastName() {
        return lastName;
    }

    public void setLastName(@Nonnull String lastName) {
        this.lastName = lastName;
    }

    public String getName() {
        return getFirstName() + " " + getLastName();
    }

    public String getNameWithTitle() {
        return (StringUtils.isBlank(getNameTitle()) ? "" : (getNameTitle() + " ")) + getName();
    }


    @Nonnull
    public String getMobileNo() {
        return mobileNo;
    }

    public void setMobileNo(@Nonnull String mobileNo) {
        this.mobileNo = mobileNo;
    }

    @Nonnull
    public String getEmail() {
        return email;
    }

    public void setEmail(@Nonnull String email) {
        this.email = email;
    }

    public Set<PostalAddress> getShippingAddresses() {
        return this.shippingAddresses;
    }

    public void setShippingAddresses(Set<PostalAddress> shippingAddresses) {
        this.shippingAddresses = shippingAddresses;
    }

    public PostalAddress getBillingAddress() {
        return this.billingAddress;
    }

    public void setBillingAddress(PostalAddress billingAddress) {
        this.billingAddress = billingAddress;
    }

    public Business getParentBusiness() {
        return this.parentBusiness;
    }

    public void setParentBusiness(Business parentBusiness) {
        this.parentBusiness = parentBusiness;
    }

    public boolean isPasswordExpired() {
        return this.passwordExpired;
    }

    public boolean getPasswordExpired() {
        return this.passwordExpired;
    }

    public void setPasswordExpired(boolean passwordExpired) {
        this.passwordExpired = passwordExpired;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public CustomerGender getGender() {
        return this.gender;
    }

    public void setGender(CustomerGender gender) {
        this.gender = gender;
    }

    @Nullable
    public AppUser getUserAccount() {
        return userAccount;
    }

    public void setUserAccount(@Nullable AppUser userAccount) {
        this.userAccount = userAccount;
    }

    public String getFullName() {
        return getNameWithTitle();
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public double getLoyaltyPoints() {
        return EComAppUtils.getLoyaltyPointsForCustomer(this);
    }

    public void setLoyaltyPoints(double loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
    }

    public String getLoyaltyPointsRounded() {
        return EComAppUtils.getRoundedLoyaltyPointsForCustomer(this);
    }

    public void setLoyaltyPointsRounded(String loyaltyPointsRounded) {
        this.loyaltyPointsRounded = loyaltyPointsRounded;
    }
}