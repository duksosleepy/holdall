package com.xor.holdall.data.model.homepage;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.UIOrdredAuditableEntity;
import com.xor.holdall.data.model.media.AppMedia;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "alternateText" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
public class HomepageBannerMedia extends UIOrdredAuditableEntity {
    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "app_media_id", nullable = false)
    private AppMedia bannerImage;

    @Nonnull
    private String alternateText = "";

    public AppMedia getBannerImage() {
        return bannerImage;
    }

    public void setBannerImage(AppMedia bannerImage) {
        this.bannerImage = bannerImage;
    }

    public String getAlternateText() {
        return alternateText;
    }

    public void setAlternateText(String alternateText) {
        this.alternateText = alternateText;
    }
}
