package com.xor.holdall.data.model.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.groundwork.domain.model.user.AppUser;
import org.springframework.data.domain.Sort;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"user.firstName"}, defaultSortProperties = {
        "userToken"}, defaultSortDirection = Sort.Direction.ASC)
public class UserLoginLogoutLogData extends AbstractEntity {

    @NotNull
    @ManyToOne
    private AppUser user;

    private LocalDateTime logDate;

    @Enumerated(EnumType.STRING)
    private UserLogDataAction action;

    @Transient
    @JsonProperty("actionStr")
    private String actionStr;

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public LocalDateTime getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDateTime logDate) {
        this.logDate = logDate;
    }

    public UserLogDataAction getAction() {
        return action;
    }

    public void setAction(UserLogDataAction action) {
        this.action = action;
    }

    public String getActionStr() {
        return CommonUtils.upperCaseToHumanFriendly(action.name());
    }

    public void setActionStr(String actionStr) {
        this.actionStr = actionStr;
    }
}
