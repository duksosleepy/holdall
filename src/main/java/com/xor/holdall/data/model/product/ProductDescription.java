package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.Transient;

@Embeddable
public class ProductDescription {
    private String title;

    private String titleVN;

    @Column(columnDefinition = "longtext default ''")
    private String description;

    @Column(columnDefinition = "longtext default ''")
    private String descriptionVN;

    @Transient
    @JsonProperty("tempId")
    private String tempId = "-1";

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTitleVN() {
        return titleVN;
    }

    public void setTitleVN(String titleVN) {
        this.titleVN = titleVN;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescriptionVN() {
        return descriptionVN;
    }

    public void setDescriptionVN(String descriptionVN) {
        this.descriptionVN = descriptionVN;
    }

    public String getTempId() {
        return tempId;
    }

    public void setTempId(String tempId) {
        this.tempId = tempId;
    }
}
