package com.xor.holdall.data.model.user.warehouse;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"firstName", "username",
        "mobileNo"}, defaultSortProperties = {
        "firstName"}, defaultSortDirection = Sort.Direction.ASC)
@Inheritance(strategy = InheritanceType.JOINED)
public class WarehouseUser extends AppUser {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @Nonnull
    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(@Nonnull Warehouse warehouse) {
        this.warehouse = warehouse;
    }
}