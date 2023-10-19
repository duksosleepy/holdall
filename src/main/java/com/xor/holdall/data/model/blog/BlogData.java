package com.xor.holdall.data.model.blog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.seodetails.SEODetails;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"title", "authorName"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy"})
public class BlogData extends AuditableEntity {

    @Nonnull
    @NotNull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String title;

    @Nonnull
    @NotNull
    @Column(columnDefinition = "text default ''")
    private String titleVn;

    @Nonnull
    @NotNull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String authorName;

    @Nonnull
    @NotNull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String content;

    @Nonnull
    @NotNull
    @Column(columnDefinition = "text default ''")
    private String contentVn;

    @Nullable
    @Column(columnDefinition = "text default ''")
    private String videoLink;

    @Nullable
    @ManyToOne
    private AppMedia featuredImage;

    @Nonnull
    @NotNull
    @Enumerated
    private BlogDataStatus status = BlogDataStatus.PUBLISHED;

    @Nonnull
    @Embedded
    private SEODetails seoDetails = new SEODetails();

    @Nonnull
    public String getTitle() {
        return title;
    }

    public void setTitle(@Nonnull String title) {
        this.title = title;
    }

    @Nonnull
    public String getTitleVn() {
        return titleVn;
    }

    public void setTitleVn(@Nonnull String titleVn) {
        this.titleVn = titleVn;
    }

    @Nonnull
    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(@Nonnull String authorName) {
        this.authorName = authorName;
    }

    @Nonnull
    public String getContent() {
        return content;
    }

    public void setContent(@Nonnull String content) {
        this.content = content;
    }

    @Nonnull
    public String getContentVn() {
        return contentVn;
    }

    public void setContentVn(@Nonnull String contentVn) {
        this.contentVn = contentVn;
    }

    @Nullable
    public String getVideoLink() {
        return videoLink;
    }

    public void setVideoLink(@Nullable String videoLink) {
        this.videoLink = videoLink;
    }

    @Nullable
    public AppMedia getFeaturedImage() {
        return featuredImage;
    }

    public void setFeaturedImage(@Nullable AppMedia featuredImage) {
        this.featuredImage = featuredImage;
    }

    @Nonnull
    public BlogDataStatus getStatus() {
        return status;
    }

    public void setStatus(@Nonnull BlogDataStatus status) {
        this.status = status;
    }

    @Nonnull
    public SEODetails getSeoDetails() {
        return seoDetails;
    }

    public void setSeoDetails(@Nonnull SEODetails seoDetails) {
        this.seoDetails = seoDetails;
    }
}
