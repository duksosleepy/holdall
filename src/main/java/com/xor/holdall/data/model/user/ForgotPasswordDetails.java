package com.xor.holdall.data.model.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "userToken" }, defaultSortProperties = {
        "userToken" }, defaultSortDirection = Direction.ASC)
public class ForgotPasswordDetails extends AbstractEntity {

    @NotBlank
    private String userToken;

    private LocalDateTime expirationDate = LocalDateTime.now().plusHours(24);

    @JsonIgnore
    @NotNull
    @ManyToOne
    private AppUser forUser;

    @NotNull
    private Boolean validLink = Boolean.TRUE;

    public String getUserToken() {
        return this.userToken;
    }

    public void setUserToken(String userToken) {
        this.userToken = userToken;
    }

    public LocalDateTime getExpirationDate() {
        return this.expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    public AppUser getForUser() {
        return this.forUser;
    }

    public void setForUser(AppUser forUser) {
        this.forUser = forUser;
    }

    public Boolean isValidLink() {
        return this.validLink;
    }

    public Boolean getValidLink() {
        return this.validLink;
    }

    public void setValidLink(Boolean validLink) {
        this.validLink = validLink;
    }
}
