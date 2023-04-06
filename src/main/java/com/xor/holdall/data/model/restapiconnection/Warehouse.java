package com.xor.holdall.data.model.restapiconnection;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "warehouseId" }, defaultSortProperties = {
        "name" }, defaultSortDirection = Direction.DESC)
public class Warehouse extends AbstractEntity {
    private String name;

    private String warehouseId;

    @NotNull
    @OneToOne
    @JoinColumn(name = "connection_id")
    private RestConnection connection;

    public Warehouse() {
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWarehouseId() {
        return this.warehouseId;
    }

    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    public RestConnection getConnection() {
        return connection;
    }

    public void setConnection(RestConnection connection) {
        this.connection = connection;
    }
}
