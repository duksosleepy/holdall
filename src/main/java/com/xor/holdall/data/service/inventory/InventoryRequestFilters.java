package com.xor.holdall.data.service.inventory;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.util.List;

public class InventoryRequestFilters {
    @Nonnull
    private String noFilter;

    @Nullable
    private Warehouse fromWarehouse;

    @Nullable
    private WarehouseUser toWarehouseManger;

    private List<ApprovalStatus> status;

    public String getNoFilter() {
        return noFilter;
    }

    public void setNoFilter(String noFilter) {
        this.noFilter = noFilter;
    }

    @Nullable
    public Warehouse getFromWarehouse() {
        return fromWarehouse;
    }

    public void setFromWarehouse(@Nullable Warehouse fromWarehouse) {
        this.fromWarehouse = fromWarehouse;
    }

    @Nullable
    public WarehouseUser getToWarehouseManger() {
        return toWarehouseManger;
    }

    public void setToWarehouseManger(@Nullable WarehouseUser toWarehouseManger) {
        this.toWarehouseManger = toWarehouseManger;
    }

    public List<ApprovalStatus> getStatus() {
        return status;
    }

    public void setStatus(List<ApprovalStatus> status) {
        this.status = status;
    }
}
