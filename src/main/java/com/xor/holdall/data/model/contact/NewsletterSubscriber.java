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
public class NewsletterSubscriber extends AbstractEntity {

    @NotBlank
    private String mailId;

    private boolean unSubscribed = false;

    public String getMailId() {
        return mailId;
    }

    public void setMailId(String mailId) {
        this.mailId = mailId;
    }

    public boolean isUnSubscribed() {
        return unSubscribed;
    }

    public void setUnSubscribed(boolean unSubscribed) {
        this.unSubscribed = unSubscribed;
    }
}
