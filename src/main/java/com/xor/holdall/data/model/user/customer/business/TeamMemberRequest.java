package com.xor.holdall.data.model.user.customer.business;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "fromEntity.firstName", "fromEntity.username",
        "fromEntity.mobileNo", "toEntity.firstName", "toEntity.username",
        "toEntity.mobileNo" }, defaultSortProperties = {
                "fromEntity.firstName" }, defaultSortDirection = Direction.ASC)
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy" })
public class TeamMemberRequest extends AuditableEntity {

    @OneToOne
    @JoinColumn(name = "from_id", nullable = false)
    public Business fromEntity;

    @OneToOne
    @JoinColumn(name = "to_id", nullable = false)
    public Customer toEntity;

    public Business getFromEntity() {
        return this.fromEntity;
    }

    public void setFromEntity(Business fromEntity) {
        this.fromEntity = fromEntity;
    }

    public Customer getToEntity() {
        return this.toEntity;
    }

    public void setToEntity(Customer toEntity) {
        this.toEntity = toEntity;
    }
}
