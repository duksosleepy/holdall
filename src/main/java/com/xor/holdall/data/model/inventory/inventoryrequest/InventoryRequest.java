package com.xor.holdall.data.model.inventory.inventoryrequest;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Sort;

import javax.persistence.*;
import javax.validation.constraints.NotEmpty;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "inwardNo", "vendor.companyName",
        "vendor.contactPersonEmail", "vendor.contactPersonMobile"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class InventoryRequest extends AuditableEntity {

    private String inventoryRequestNo;

    @NotEmpty(message = "Please add request items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "inventory_request_id")
    Set<InventoryRequestItem> inventoryRequestItems = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "to_warehouse_id")
    private Warehouse toWarehouse;

    @ManyToOne
    @JoinColumn(name = "to_manager_id")
    private WarehouseUser toManager;

    @ManyToOne
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @Column(columnDefinition = "text default ''")
    private String notes;

    public String getInventoryRequestNo() {
        return inventoryRequestNo;
    }

    public void setInventoryRequestNo(String inventoryRequestNo) {
        this.inventoryRequestNo = inventoryRequestNo;
    }

    public Set<InventoryRequestItem> getInventoryRequestItems() {
        return inventoryRequestItems;
    }

    public void setInventoryRequestItems(Set<InventoryRequestItem> inventoryRequestItems) {
        this.inventoryRequestItems = inventoryRequestItems;
    }

    public Warehouse getToWarehouse() {
        return toWarehouse;
    }

    public void setToWarehouse(Warehouse toWarehouse) {
        this.toWarehouse = toWarehouse;
    }

    public WarehouseUser getToManager() {
        return toManager;
    }

    public void setToManager(WarehouseUser toManager) {
        this.toManager = toManager;
    }

    public Warehouse getFromWarehouse() {
        return fromWarehouse;
    }

    public void setFromWarehouse(Warehouse fromWarehouse) {
        this.fromWarehouse = fromWarehouse;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
