package com.xor.holdall.data.model.user.customer.business;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "businessName", "gstNo", "phoneNo",
                "mobileNo" }, defaultSortProperties = { "firstName" }, defaultSortDirection = Direction.ASC)
public class CompanyAccountBusiness extends Business implements HasRestConnectionExternalData {

        @Nullable
        @ManyToMany(cascade = CascadeType.ALL)
        @JoinTable(name = "company_account_business_external_data")
        @OrderBy("connection.id")
        private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

        public Set<RestConnectionExternalData> getRestConnectionData() {
                return this.restConnectionData;
        }

        public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
                this.restConnectionData = restConnectionData;
        }

}
