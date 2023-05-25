package com.xor.holdall.data.model.inventory.inventoryrequestshipment;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.inventory.InventoryTypeAccessValueResolver;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "inventoryRequestShipmentNo", "toWarehouse.name",
        "notes"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC,
        accessValidationProperty = {"toWarehouse", "fromWarehouse"},
        accessorValueResolver = InventoryTypeAccessValueResolver.class)
public class InventoryRequestShipment extends AuditableEntity {
    @NotEmpty(message = "Please add shipment items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "inventory_request_shipment_id")
    Set<InventoryRequestShipmentItem> requestShipmentItems = new HashSet<>();
    @Nonnull
    private String inventoryRequestShipmentNo = "";
    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "to_warehouse_id")
    private Warehouse toWarehouse;

    @ManyToOne
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private WarehouseUser receiver;

    @Nonnull
    @Enumerated
    private InventoryRequestShipmentStatus shipmentStatus;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "request_id")
    private InventoryRequest inventoryRequest;

    @Column(columnDefinition = "text default ''")
    private String notes;

    @NotNull
    @OneToMany(mappedBy = "forShipment")
    private Set<InventoryRequestReceive> receives = new HashSet<>();

    public String getInventoryRequestShipmentNo() {
        return inventoryRequestShipmentNo;
    }

    public void setInventoryRequestShipmentNo(String inventoryRequestShipmentNo) {
        this.inventoryRequestShipmentNo = inventoryRequestShipmentNo;
    }

    public Set<InventoryRequestShipmentItem> getRequestShipmentItems() {
        return requestShipmentItems;
    }

    public void setRequestShipmentItems(Set<InventoryRequestShipmentItem> requestShipmentItems) {
        this.requestShipmentItems = requestShipmentItems;
    }

    public Warehouse getToWarehouse() {
        return toWarehouse;
    }

    public void setToWarehouse(Warehouse toWarehouse) {
        this.toWarehouse = toWarehouse;
    }

    public Warehouse getFromWarehouse() {
        return fromWarehouse;
    }

    public void setFromWarehouse(Warehouse fromWarehouse) {
        this.fromWarehouse = fromWarehouse;
    }

    public WarehouseUser getReceiver() {
        return receiver;
    }

    public void setReceiver(WarehouseUser receiver) {
        this.receiver = receiver;
    }

    public InventoryRequestShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public void setShipmentStatus(InventoryRequestShipmentStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public InventoryRequest getInventoryRequest() {
        return inventoryRequest;
    }

    public void setInventoryRequest(InventoryRequest inventoryRequest) {
        this.inventoryRequest = inventoryRequest;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Set<InventoryRequestReceive> getReceives() {
        return receives;
    }

    public void setReceives(Set<InventoryRequestReceive> receives) {
        this.receives = receives;
    }
}
