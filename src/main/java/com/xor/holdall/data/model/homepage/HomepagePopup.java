package com.xor.holdall.data.model.homepage;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.media.AppMedia;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "popUMedia.name" }, defaultSortProperties = {
        "creationDate" }, defaultSortDirection = Direction.DESC)
public class HomepagePopup extends AuditableEntity {

    @Nonnull
    @NotBlank
    private String popupName = "";

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "app_media_id", nullable = false)
    private AppMedia popUMedia;

    private boolean active;

    public String getPopupName() {
        return this.popupName;
    }

    public void setPopupName(String popupName) {
        this.popupName = popupName;
    }

    public AppMedia getPopUMedia() {
        return popUMedia;
    }

    public void setPopUMedia(AppMedia popUMedia) {
        this.popUMedia = popUMedia;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean getActive() {
        return this.active;
    }
}
