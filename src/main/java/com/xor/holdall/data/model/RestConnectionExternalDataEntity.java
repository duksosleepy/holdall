package com.xor.holdall.data.model;

import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.annotation.Nullable;
import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public class RestConnectionExternalDataEntity extends UIOrdredAuditableEntity implements HasRestConnectionExternalData {

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "external_data_entity_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    @Override
    public Set<RestConnectionExternalData> getRestConnectionData() {
        return this.restConnectionData;
    }

    @Override
    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
    }
}
