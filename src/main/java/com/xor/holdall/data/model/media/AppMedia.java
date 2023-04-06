package com.xor.holdall.data.model.media;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
public class AppMedia extends AuditableEntity {

    @NotBlank
    private String name;

    @NotBlank
    private String mediaPath;

    @NotBlank
    private String alternateText;

    @ElementCollection
    private Set<String> appMediaTags;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMediaPath() {
        return this.mediaPath;
    }

    public void setMediaPath(String mediaPath) {
        this.mediaPath = mediaPath;
    }

    public String getAlternateText() {
        return this.alternateText;
    }

    public void setAlternateText(String alternateText) {
        this.alternateText = alternateText;
    }

    public Set<String> getAppMediaTags() {
        return appMediaTags;
    }

    public void setAppMediaTags(Set<String> appMediaTags) {
        this.appMediaTags = appMediaTags;
    }
}
