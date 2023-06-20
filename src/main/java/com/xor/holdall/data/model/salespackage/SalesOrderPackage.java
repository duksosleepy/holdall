package com.xor.holdall.data.model.salespackage;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.SOShippingDetails;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderShippingMethod;
import com.xor.holdall.data.model.salesorder.trackingdetails.SalesOrderTrackingDetails;
import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "packageNo"}, defaultSortProperties = {"creationDate"}, defaultSortDirection = Sort.Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class SalesOrderPackage extends ApprovableEntity {
    private String packageNo;

    @Nonnull
    @NotNull
    @Enumerated
    private SalesOrderPackageStatus status = SalesOrderPackageStatus.PACKAGED;

    @JsonBackReference("package_order")
    @NotNull
    @ManyToOne
    @JoinColumn(name = "for_order_id")
    private SalesOrder forOrder;

    @NotEmpty(message = "Please add items to package")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "sales_order_package_id")
    private Set<SalesOrderPackageItem> items;

    @NotNull
    @Column(nullable = false)
    @JsonView({JsonDataView.MinimalData.class, JsonDataView.CompleteData.class})
    private LocalDate packageDate = LocalDate.now();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "shipping_address_id")
    private PostalAddress shippingAddress;

    private SalesOrderShippingMethod shippingMethod;

    @Nullable
    private SOShippingDetails shippingDetails = new SOShippingDetails();

    @Nonnull
    @NotNull
    private String packagingSlipPath = "";

    @Nonnull
    @JsonView({JsonDataView.CompleteData.class})
    @ElementCollection
    @CollectionTable(name = "sales_order_tracking_details")
    private List<SalesOrderTrackingDetails> trackingDetails = new ArrayList<>();

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String packageDetails = "";

    @Nonnull
    @Column(columnDefinition = "text default ''")
    private String packageNotes = "";

    @Nonnull
    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;


    public String getPackageNo() {
        return packageNo;
    }

    public void setPackageNo(String packageNo) {
        this.packageNo = packageNo;
    }

    public SalesOrderPackageStatus getStatus() {
        return status;
    }

    public void setStatus(SalesOrderPackageStatus status) {
        this.status = status;
    }

    public SalesOrder getForOrder() {
        return forOrder;
    }

    public void setForOrder(SalesOrder forOrder) {
        this.forOrder = forOrder;
    }

    public Set<SalesOrderPackageItem> getItems() {
        return items;
    }

    public void setItems(Set<SalesOrderPackageItem> items) {
        this.items = items;
    }

    public LocalDate getPackageDate() {
        return packageDate;
    }

    public void setPackageDate(LocalDate packageDate) {
        this.packageDate = packageDate;
    }

    public PostalAddress getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(PostalAddress shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public SalesOrderShippingMethod getShippingMethod() {
        return shippingMethod;
    }

    public void setShippingMethod(SalesOrderShippingMethod shippingMethod) {
        this.shippingMethod = shippingMethod;
    }

    @Nullable
    public SOShippingDetails getShippingDetails() {
        return shippingDetails;
    }

    public void setShippingDetails(@Nullable SOShippingDetails shippingDetails) {
        this.shippingDetails = shippingDetails;
    }

    public String getPackagingSlipPath() {
        return packagingSlipPath;
    }

    public void setPackagingSlipPath(String packagingSlipPath) {
        this.packagingSlipPath = packagingSlipPath;
    }

    public List<SalesOrderTrackingDetails> getTrackingDetails() {
        return trackingDetails;
    }

    public void setTrackingDetails(List<SalesOrderTrackingDetails> trackingDetails) {
        this.trackingDetails = trackingDetails;
    }

    public String getPackageDetails() {
        return packageDetails;
    }

    public void setPackageDetails(String packageDetails) {
        this.packageDetails = packageDetails;
    }

    public String getPackageNotes() {
        return packageNotes;
    }

    public void setPackageNotes(String packageNotes) {
        this.packageNotes = packageNotes;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }
}