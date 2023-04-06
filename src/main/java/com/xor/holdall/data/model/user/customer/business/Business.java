package com.xor.holdall.data.model.user.customer.business;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.user.customer.Customer;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "businessName",
                "gstNo",
                "phoneNo", "mobileNo" }, defaultSortProperties = {
                                "firstName" }, defaultSortDirection = Direction.ASC)
@Inheritance(strategy = InheritanceType.JOINED)
public class Business extends ApprovableEntity {
        @Nonnull
        @NotNull(message = "Please enter value")
        @NotBlank(message = "Please enter valid value")
        private String gstNo;

        @Nonnull
        @NotNull(message = "Please enter pan no")
        @NotBlank(message = "Please enter valid pan no")
        private String panNo;

        @Nonnull
        private LocalDate dateOfIncorporation = LocalDate.now();

        @NotBlank(message = "Please enter business name")
        @Nonnull
        @NotNull
        private String businessName;

        @NotBlank(message = "Please enter trade name")
        @Nonnull
        @NotNull
        private String tradeName;

        private String phoneNo;

        @Nullable
        @OneToOne
        @JoinColumn(name = "owner_id", nullable = true)
        private Customer businessAdmin;

        @Embedded
        private PostalAddress billingAddress;

        @JsonIgnore
        @Nonnull
        @OneToMany(mappedBy = "parentBusiness")
        private Set<@Nonnull Customer> teamMembers = new HashSet<>();

        @NotBlank(message = "Please enter trade name")
        @Nonnull
        @NotNull
        private String stauts = "";

        public String getGstNo() {
                return this.gstNo;
        }

        public void setGstNo(String gstNo) {
                this.gstNo = gstNo;
        }

        public String getPanNo() {
                return this.panNo;
        }

        public void setPanNo(String panNo) {
                this.panNo = panNo;
        }

        public LocalDate getDateOfIncorporation() {
                return this.dateOfIncorporation;
        }

        public void setDateOfIncorporation(LocalDate dateOfIncorporation) {
                this.dateOfIncorporation = dateOfIncorporation;
        }

        public String getBusinessName() {
                return this.businessName;
        }

        public void setBusinessName(String businessName) {
                this.businessName = businessName;
        }

        public String getTradeName() {
                return this.tradeName;
        }

        public void setTradeName(String tradeName) {
                this.tradeName = tradeName;
        }

        public String getPhoneNo() {
                return this.phoneNo;
        }

        public void setPhoneNo(String phoneNo) {
                this.phoneNo = phoneNo;
        }

        public Set<@Nonnull Customer> getTeamMembers() {
                return this.teamMembers;
        }

        public void setTeamMembers(Set<@Nonnull Customer> teamMembers) {
                this.teamMembers = teamMembers;
        }

        public Customer getBusinessAdmin() {
                return this.businessAdmin;
        }

        public void setBusinessAdmin(Customer businessAdmin) {
                this.businessAdmin = businessAdmin;
        }

        public PostalAddress getBillingAddress() {
                return this.billingAddress;
        }

        public void setBillingAddress(PostalAddress billingAddress) {
                this.billingAddress = billingAddress;
        }

        public String getStauts() {
                return this.stauts;
        }

        public void setStauts(String stauts) {
                this.stauts = stauts;
        }
}
