package com.xor.holdall.data.model.warehouse;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.postal.PostalAddress;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nonnull;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "warehouseId", "code"}, defaultSortProperties = {
        "name"}, defaultSortDirection = Direction.DESC)
public class Warehouse extends AbstractEntity {

    @NotNull
    @Nonnull
    @NotBlank(message = "Please enter warehouse name")
    private String name;

    @NotNull
    @Nonnull
    @NotBlank(message = "Please enter warehouse code")
    @Size(min = 1, max = 5, message = "Please enter code, min 1 character max 5 characters")
    private String code = "";


    @Nonnull
    @NotNull
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "addressId")
    private PostalAddress address = new PostalAddress();

    private boolean defaultForFrontend = false;

    private boolean showOnFrontend = false;


    @Nonnull
    public String getName() {
        return this.name;
    }

    public void setName(@Nonnull String name) {
        this.name = name;
    }

    @Nonnull
    public String getCode() {
        return code;
    }

    public void setCode(@Nonnull String code) {
        this.code = code;
    }

    @Nonnull
    public PostalAddress getAddress() {
        return address;
    }

    public void setAddress(@Nonnull PostalAddress address) {
        this.address = address;
    }

    public String getFullAddress() {
        return address.toString();
    }

    public boolean isDefaultForFrontend() {
        return defaultForFrontend;
    }

    public void setDefaultForFrontend(boolean defaultForFrontend) {
        this.defaultForFrontend = defaultForFrontend;
    }

    public boolean isShowOnFrontend() {
        return showOnFrontend;
    }

    public void setShowOnFrontend(boolean showOnFrontend) {
        this.showOnFrontend = showOnFrontend;
    }
}