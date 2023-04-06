package com.xor.holdall.data.model.restapiconnection;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import dev.hilla.Nonnull;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "clientId" }, defaultSortProperties = {
        "name" })
public class TempRestConnectionDetails extends AuditableEntity {

    @NotBlank(message = "Please enter connection name")
    @Nonnull
    @Column(name = "connecion_name")
    private String name;

    @NotBlank(message = "Please enter client id")
    @Nonnull
    @Column(name = "client_id")
    private String clientId;

    @NotBlank(message = "Please enter client secret")
    @Nonnull
    @Column(name = "client_secret")
    private String clientSecret;

    @NotBlank(message = "Please enter organization id")
    @Nonnull
    @Column(name = "org_id")
    private String organizationId;

    @NotNull
    @Nonnull
    private Boolean authorized = Boolean.FALSE;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClientId() {
        return this.clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public String getClientSecret() {
        return this.clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public String getOrganizationId() {
        return this.organizationId;
    }

    public void setOrganizationId(String organizationId) {
        this.organizationId = organizationId;
    }

    public Boolean isAuthorized() {
        return this.authorized;
    }

    public Boolean getAuthorized() {
        return this.authorized;
    }

    public void setAuthorized(Boolean authorized) {
        this.authorized = authorized;
    }

}
