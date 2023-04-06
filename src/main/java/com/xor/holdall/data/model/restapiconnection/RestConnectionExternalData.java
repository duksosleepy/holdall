package com.xor.holdall.data.model.restapiconnection;

import com.xor.groundwork.domain.model.entities.AbstractEntity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

@Entity
public class RestConnectionExternalData extends AbstractEntity implements Comparable<RestConnectionExternalData> {

    @NotNull
    @ManyToOne
    @JoinColumn(name = "connection_id")
    private RestConnection connection;

    @ElementCollection
    @MapKeyColumn(name = "external_data_key")
    @Column(name = "data_id")
    @CollectionTable(name = "connection_external_data", joinColumns = @JoinColumn(name = "external_data_id"))
    private Map<String, String> externalData = new HashMap<>();

    public RestConnection getConnection() {
        return this.connection;
    }

    public void setConnection(RestConnection connection) {
        this.connection = connection;
    }

    public Map<String, String> getExternalData() {
        return this.externalData;
    }

    public void setExternalData(Map<String, String> externalData) {
        this.externalData = externalData;
    }

    @Override
    public int compareTo(RestConnectionExternalData toCompare) {
        if (this.getConnection() == null) {
            return -1;
        }
        if (this.getConnection().getId() != toCompare.getId()) {
            return 1;
        }

        return 0;
    }

}
