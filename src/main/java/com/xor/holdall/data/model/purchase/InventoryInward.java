package com.xor.holdall.data.model.purchase;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Sort;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "inwardNo", "vendor.companyName",
        "vendor.contactPersonEmail", "vendor.contactPersonMobile"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class InventoryInward extends AuditableEntity {

    @NotEmpty(message = "Please add order items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "inward_id")
    Set<InventoryInwardItem> inventoryInwardItems = new HashSet<>();

    private String inwardNo = "";
    @NotNull
    @ManyToOne
    private Vendor vendor;

    @Nullable
    @ManyToOne
    private Warehouse warehouse;

    @NotNull
    private LocalDate inwardDate;

    private double subtotal;
    private double totalTax;

    private double total;

    @Transient
    @JsonProperty("orderSubTotalFormatted")
    private String orderSubTotalFormatted;

    @Transient
    @JsonProperty("totalAmountFormatted")
    private String totalAmountFormatted;


    public String getInwardNo() {
        return inwardNo;
    }

    public void setInwardNo(String inwardNo) {
        this.inwardNo = inwardNo;
    }

    public Set<InventoryInwardItem> getInventoryInwardItems() {
        return inventoryInwardItems;
    }

    public void setInventoryInwardItems(Set<InventoryInwardItem> inventoryInwardItems) {
        this.inventoryInwardItems = inventoryInwardItems;
    }

    public Vendor getVendor() {
        return vendor;
    }

    public void setVendor(Vendor vendor) {
        this.vendor = vendor;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public LocalDate getInwardDate() {
        return inwardDate;
    }

    public void setInwardDate(LocalDate inwardDate) {
        this.inwardDate = inwardDate;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getTotalTax() {
        return totalTax;
    }

    public void setTotalTax(double totalTax) {
        this.totalTax = totalTax;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getOrderSubTotalFormatted() {
        return CommonUtils.formatToCurrency(subtotal);
    }

    public String getTotalAmountFormatted() {
        return CommonUtils.formatToCurrency(total);
    }
}
