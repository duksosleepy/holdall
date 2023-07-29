package com.xor.holdall.data.model.inventory.damagedtransfer;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.accessvalueresolvers.FromToWarehouseTypeAccessValueResolver;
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
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"id", "requestNo", "toWarehouse.name",
        "toWarehouse.code"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC,
        accessValidationProperty = {"fromWarehouse", "toWarehouse"},
        accessorValueResolver = FromToWarehouseTypeAccessValueResolver.class)
public class DamagedTransferRequest extends AuditableEntity {

    @NotEmpty(message = "Please add items")
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "damaged_transfer_id")
    Set<DamagedTransferItem> damagedTransferItems = new HashSet<>();
    @Nonnull
    private String damagedTransferNo = "";
    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "to_warehouse_id")
    private Warehouse toWarehouse;

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "to_manager_id")
    private WarehouseUser toManager;

    @ManyToOne
    @JoinColumn(name = "from_warehouse_id")
    private Warehouse fromWarehouse;

    @Column(columnDefinition = "text default ''")
    private String notes;

    public String getDamagedTransferNo() {
        return damagedTransferNo;
    }

    public void setDamagedTransferNo(String damagedTransferNo) {
        this.damagedTransferNo = damagedTransferNo;
    }

    public Set<DamagedTransferItem> getDamagedTransferItems() {
        return damagedTransferItems;
    }

    public void setDamagedTransferItems(Set<DamagedTransferItem> damagedTransferItems) {
        this.damagedTransferItems = damagedTransferItems;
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
