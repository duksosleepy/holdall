package com.xor.holdall.data.model.carrier;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.holdall.restdataoperations.vnpost.VNPostRestDataOperations;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class VNPostDispatchCarrier extends DispatchCarrier {

    @NotBlank
    String username;

    @NotBlank
    String password;

    @NotBlank
    String customerCode;

    public VNPostDispatchCarrier() {
        setName("VN Post");
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public VNPostRestDataOperations createRestDataOperations() {
        return new VNPostRestDataOperations(this.getUsername(), this.getPassword(), this.getCustomerCode());
    }
}
