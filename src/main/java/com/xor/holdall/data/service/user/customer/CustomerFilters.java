package com.xor.holdall.data.service.user.customer;

import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;

public class CustomerFilters {
    private String searchTerm;
    private LocalDateTime registrationDate;

    public CustomerFilters() {
    }

    public String getSearchTerm() {
        return this.searchTerm;
    }

    public void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm;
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

        if (StringUtils.isNotBlank(searchTerm)) {
            result.append(searchTerm).append(", ");
        }

        return result.toString();
    }

    public boolean isEmptyFilter() {
        return (StringUtils.isBlank(searchTerm));
    }
}
