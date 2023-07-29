package com.xor.holdall.data.model.salesinvoice;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"invoiceNo", "customer.firstName",
        "customer.lastName", "customer.mobileNo"},
        defaultSortProperties = {"creationDate"}, defaultSortDirection = Sort.Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesInvoiceVoucher extends AuditableEntity {

    @NotBlank
    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String voucherCode;

    @NotNull
    @Min(value = 1, message = "Please enter valid discount")
    private Double discountInPercent;

    @ManyToMany
    @NotEmpty
    private Set<Warehouse> forWarehouses;

    @Nonnull
    public String getVoucherCode() {
        return voucherCode;
    }

    public void setVoucherCode(@Nonnull String voucherCode) {
        this.voucherCode = voucherCode;
    }

    public Double getDiscountInPercent() {
        return discountInPercent;
    }

    public void setDiscountInPercent(Double discountInPercent) {
        this.discountInPercent = discountInPercent;
    }

    public Set<Warehouse> getForWarehouses() {
        return forWarehouses;
    }

    public void setForWarehouses(Set<Warehouse> forWarehouses) {
        this.forWarehouses = forWarehouses;
    }
}
