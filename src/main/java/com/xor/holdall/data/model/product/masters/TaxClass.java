package com.xor.holdall.data.model.product.masters;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.annotations.validation.GWNoDuplication;
import com.xor.holdall.data.model.RestConnectionExternalDataEntity;
import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.restendpoint.RestEndpointConstants;

import javax.annotation.Nonnull;
import javax.persistence.Entity;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name" }, defaultSortProperties = {
        "uiOrder" })
public class TaxClass extends RestConnectionExternalDataEntity {

    @Nonnull
    @NotBlank
    private String name;

    @Nonnull
    @NotNull(message = "Please select tax")
    @Min(value = 0, message = "Please enter tax")
    @GWNoDuplication(message = "Entered tax class already exists")
    private Double tax;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getTax() {
        return this.tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }
}
