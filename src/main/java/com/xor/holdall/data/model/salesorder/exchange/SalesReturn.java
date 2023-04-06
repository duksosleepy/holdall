package com.xor.holdall.data.model.salesorder.exchange;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "id", "salesReturnNo" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy" })
public class SalesReturn extends ApprovableEntity implements HasRestConnectionExternalData {

    private String salesReturnNo;

    @NotNull
    @OneToOne
    @JoinColumn(name = "for_order_id")
    private SalesOrder forOrder;

    @NotNull
    @OneToOne
    @JoinColumn(name = "placed_order_id")
    private SalesOrder placedOrder;

    @NotEmpty(message = "Please add return items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "sales_return_id")
    private Set<SalesReturnItem> items;

    @NotNull
    @Column(nullable = false)
    @JsonView({ JsonDataView.MinimalData.class, JsonDataView.CompleteData.class })
    private LocalDate orderDate = LocalDate.now();

    @JsonIgnore
    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "sales_return_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    public String getSalesReturnNo() {
        return this.salesReturnNo;
    }

    public void setSalesReturnNo(String salesReturnNo) {
        this.salesReturnNo = salesReturnNo;
    }

    public SalesOrder getForOrder() {
        return this.forOrder;
    }

    public void setForOrder(SalesOrder forOrder) {
        this.forOrder = forOrder;
    }

    public SalesOrder getPlacedOrder() {
        return this.placedOrder;
    }

    public void setPlacedOrder(SalesOrder placedOrder) {
        this.placedOrder = placedOrder;
    }

    public Set<SalesReturnItem> getItems() {
        return this.items;
    }

    public void setItems(Set<SalesReturnItem> items) {
        this.items = items;
    }

    public LocalDate getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }

}
