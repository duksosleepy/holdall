package com.xor.holdall.data.model.inventory.inventoryrequestshipment;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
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
        "fromWarehouse.name", "vendor.contactPersonMobile"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class InventoryRequestReceive extends AuditableEntity {
    @NotEmpty(message = "Please add items to receive")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "inventory_request_receive_id")
    Set<InventoryRequestReceiveItem> itemsReceived = new HashSet<>();

    @Nonnull
    private String inventoryRequestReceiveNo = "";

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse receivedAt;

    @ManyToOne
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "for_shipment_id")
    private InventoryRequestShipment forShipment;

    @Column(columnDefinition = "text default ''")
    private String notes;

    public Set<InventoryRequestReceiveItem> getItemsReceived() {
        return itemsReceived;
    }

    public void setItemsReceived(Set<InventoryRequestReceiveItem> itemsReceived) {
        this.itemsReceived = itemsReceived;
    }

    public String getInventoryRequestReceiveNo() {
        return inventoryRequestReceiveNo;
    }

    public void setInventoryRequestReceiveNo(String inventoryRequestReceiveNo) {
        this.inventoryRequestReceiveNo = inventoryRequestReceiveNo;
    }

    public Warehouse getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Warehouse receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Warehouse getFromWarehouse() {
        return fromWarehouse;
    }

    public void setFromWarehouse(Warehouse fromWarehouse) {
        this.fromWarehouse = fromWarehouse;
    }

    public InventoryRequestShipment getForShipment() {
        return forShipment;
    }

    public void setForShipment(InventoryRequestShipment forShipment) {
        this.forShipment = forShipment;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
