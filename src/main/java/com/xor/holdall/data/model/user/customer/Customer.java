package com.xor.holdall.data.model.user.customer;

import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.user.customer.business.Business;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.StringTokenizer;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "firstName", "username",
        "mobileNo" }, defaultSortProperties = {
                "firstName" }, defaultSortDirection = Direction.ASC)
@Inheritance(strategy = InheritanceType.JOINED)
public class Customer extends AppUser implements HasRestConnectionExternalData {

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    @JsonView({ JsonDataView.CompleteData.class })
    private Set<CustomerShippingAddress> shippingAddresses = new HashSet<>();

    @Embedded
    @JsonView({ JsonDataView.CompleteData.class })
    private PostalAddress billingAddress;

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "customer_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    @Nullable
    @ManyToOne
    @JoinColumn(name = "parent_business_id")
    @JsonView({ JsonDataView.CompleteData.class })
    private Business parentBusiness;

    private boolean passwordExpired = false;

    @Nullable
    private LocalDate birthDate;

    @Nullable
    @Enumerated(EnumType.ORDINAL)
    private CustomerGender gender;

    public Set<CustomerShippingAddress> getShippingAddresses() {
        return this.shippingAddresses;
    }

    public void setShippingAddresses(Set<CustomerShippingAddress> shippingAddresses) {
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

    @Override
    public String getRoles() {
        StringBuilder result = new StringBuilder();
        StringTokenizer tokenizer = new StringTokenizer(super.getRoles(), ",");
        while (tokenizer.hasMoreTokens()) {
            String role = tokenizer.nextToken();
            result.append(role.replaceFirst("ROLE_", ""));
            if (tokenizer.hasMoreTokens()) {
                result.append(", ");
            }
        }

        return result.toString();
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

    public Set<RestConnectionExternalData> getRestConnectionData() {
        return this.restConnectionData;
    }

    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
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
}
