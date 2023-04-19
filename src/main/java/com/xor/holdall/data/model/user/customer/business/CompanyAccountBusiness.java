package com.xor.holdall.data.model.user.customer.business;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"businessName", "gstNo", "phoneNo",
        "mobileNo"}, defaultSortProperties = {"firstName"}, defaultSortDirection = Direction.ASC)
public class CompanyAccountBusiness extends Business {

}