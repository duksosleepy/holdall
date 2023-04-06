package com.xor.holdall.data.service.user.customer;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;

public class CustomerFilters {
    private String searchTerm;
    private List<String> roles;
    private LocalDateTime registrationDate;

    public CustomerFilters() {
    }

    public CustomerFilters(List<String> roles) {
        this.roles = roles;
    }

    public String getSearchTerm() {
        return this.searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
    }

    public List<String> getRoles() {
        return this.roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public LocalDateTime getRegistrationDate() {
        return this.registrationDate;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        if (StringUtils.isNotBlank(searchTerm) && CollectionUtils.isNotEmpty(getRoles())) {
            return "NA";
        }

        if (StringUtils.isNotBlank(searchTerm)) {
            result.append(searchTerm).append(", ");
        }

        if (CollectionUtils.isNotEmpty(getRoles())) {
            result.append("Role Filters: ");
            Iterator<String> iterator = getRoles().iterator();
            while (iterator.hasNext()) {
                result.append(iterator.next());
                if (iterator.hasNext()) {
                    result.append(", ");
                }
            }
        }

        return result.toString();
    }

    public boolean isEmptyFilter() {
        return (StringUtils.isBlank(searchTerm) && CollectionUtils.isEmpty(getRoles()));
    }
}
