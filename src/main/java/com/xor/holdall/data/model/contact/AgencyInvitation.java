package com.xor.holdall.data.model.contact;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;


@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "mailId" }, defaultSortProperties = {
        "mailId" }, defaultSortDirection = Sort.Direction.ASC)
public class AgencyInvitation extends AbstractEntity {

    @NotBlank
    private String mailId;

    public String getMailId() {
        return mailId;
    }

    public void setMailId(String mailId) {
        this.mailId = mailId;
    }
}
