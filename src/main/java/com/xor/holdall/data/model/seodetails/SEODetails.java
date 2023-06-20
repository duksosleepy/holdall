package com.xor.holdall.data.model.seodetails;

import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Embeddable
public class SEODetails implements Serializable {
    @Nonnull
    @Column(name = "permanent_link", columnDefinition = "text default ''")
    private String permanentLink = "";

    @Nonnull
    @ElementCollection
    private List<@Nonnull String> metaKeywords = new ArrayList<>();

    @Nonnull
    private String metaDescription = "";

    public String getPermanentLink() {
        return permanentLink;
    }

    public void setPermanentLink(String permanentLink) {
        this.permanentLink = permanentLink;
    }

    public List<String> getMetaKeywords() {
        return metaKeywords;
    }

    public void setMetaKeywords(List<String> metaKeywords) {
        this.metaKeywords = metaKeywords;
    }

    public String getMetaDescription() {
        return metaDescription;
    }

    public void setMetaDescription(String metaDescription) {
        this.metaDescription = metaDescription;
    }
}
