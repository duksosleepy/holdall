package com.xor.holdall.data.model.product;

import com.xor.groundwork.domain.model.user.AppUser;
import dev.hilla.Nonnull;

import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Embeddable
public class BackOrderDetails implements Serializable {
    @Nonnull
    private boolean allowBackOrders = false;

    @Nonnull
    private boolean allowAllUsers = false;

    @Nonnull
    @ManyToMany
    @JoinTable(name = "product_back_order_allowed_users", joinColumns = {
            @JoinColumn(name = "product_id") }, inverseJoinColumns = @JoinColumn(name = "app_user_id"))
    private Set<AppUser> backOrderAllowedList = new HashSet<>();

    @Nonnull
    private Long updatedBy = -1l;

    public boolean isAllowBackOrders() {
        return this.allowBackOrders;
    }

    public boolean getAllowBackOrders() {
        return this.allowBackOrders;
    }

    public void setAllowBackOrders(boolean allowBackOrders) {
        this.allowBackOrders = allowBackOrders;
    }

    public boolean isAllowAllUsers() {
        return this.allowAllUsers;
    }

    public boolean getAllowAllUsers() {
        return this.allowAllUsers;
    }

    public void setAllowAllUsers(boolean allowAllUsers) {
        this.allowAllUsers = allowAllUsers;
    }

    public Set<AppUser> getBackOrderAllowedList() {
        return this.backOrderAllowedList;
    }

    public void setBackOrderAllowedList(Set<AppUser> backOrderAllowedList) {
        this.backOrderAllowedList = backOrderAllowedList;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
