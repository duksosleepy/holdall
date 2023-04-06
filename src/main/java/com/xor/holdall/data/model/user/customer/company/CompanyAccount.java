package com.xor.holdall.data.model.user.customer.company;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.holdall.data.model.user.customer.Customer;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.validation.constraints.NotNull;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "firstName", "username",
                "mobileNo" }, defaultSortProperties = {
                                "firstName" }, defaultSortDirection = Direction.ASC)
public class CompanyAccount extends Customer {

        @Nonnull
        @NotNull(message = "Please enter designation")
        // @NotBlank(message = "Please enter valid value")
        private String designation = "";

        public String getDesignation() {
                return this.designation;
        }

        public void setDesignation(String designation) {
                this.designation = designation;
        }
}
