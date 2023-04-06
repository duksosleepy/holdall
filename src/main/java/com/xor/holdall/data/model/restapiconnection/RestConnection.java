package com.xor.holdall.data.model.restapiconnection;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.OneToOne;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "clientId" }, defaultSortProperties = {
        "name" })
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy" })
public class RestConnection extends AuditableEntity {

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

    @Column(name = "access_token")
    private String accessToken;

    @Column(name = "refresh_token")
    private String refreshToken;

    private String tokenExpiry;

    @Nullable
    @JsonProperty(access = Access.READ_ONLY)
    protected LocalDateTime tokenUpdateDate = null;

    @JsonIgnore
    @OneToOne(mappedBy = "connection")
    private Warehouse warehouse;

    @Embedded
    private TranportItemDetails transportItem;

    public RestConnection() {
    }

    public RestConnection(TempRestConnectionDetails fromTemp, APITokenResponse tokenResponse) {
        this.setName(fromTemp.getName());
        this.setClientId(fromTemp.getClientId());
        this.setClientSecret(fromTemp.getClientSecret());
        this.setOrganizationId(fromTemp.getOrganizationId());
        this.setAccessToken(tokenResponse.getAccess_token());
        this.setRefreshToken(tokenResponse.getRefresh_token());
        this.setTokenExpiry(tokenResponse.getExpires_in());
    }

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

    public String getAccessToken() {
        return this.accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public String getRefreshToken() {
        return this.refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getTokenExpiry() {
        return this.tokenExpiry;
    }

    public void setTokenExpiry(String tokenExpiry) {
        this.tokenExpiry = tokenExpiry;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public void setWarehouse(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    public TranportItemDetails getTransportItem() {
        return this.transportItem;
    }

    public void setTransportItem(TranportItemDetails transportItem) {
        this.transportItem = transportItem;
    }

    public LocalDateTime getTokenUpdateDate() {
        return this.tokenUpdateDate;
    }

    public void setTokenUpdateDate(LocalDateTime tokenUpdateDate) {
        this.tokenUpdateDate = tokenUpdateDate;
    }

}
