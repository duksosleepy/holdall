package com.xor.holdall.data.model.postal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "code"},
        defaultSortProperties = {"name"}, defaultSortDirection = Sort.Direction.ASC)
public class PostalProvince extends AbstractEntity {

    @NotBlank
    private String name;

    @NotNull
    private String code;

    @NotNull
    @Enumerated(EnumType.STRING)
    private PostalCountry country;

    @Transient
    @JsonProperty("nameWithCode")
    private String nameWithCode;

    @NotNull
    private String vnPostCode = "";

    public PostalProvince() {
    }

    public PostalProvince(String name, String code, PostalCountry country) {
        this.name = name;
        this.code = code;
        this.country = country;
        this.vnPostCode = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public PostalCountry getCountry() {
        return country;
    }

    public void setCountry(PostalCountry country) {
        this.country = country;
    }

    public String getNameWithCode() {
        return getName() + " - " + getCode();
    }

    public void setNameWithCode(String nameWithCode) {
        this.nameWithCode = nameWithCode;
    }

    public String getVnPostCode() {
        return vnPostCode;
    }

    public void setVnPostCode(String vnPostCode) {
        this.vnPostCode = vnPostCode;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        if (StringUtils.isNotBlank(getName())) {
            result.append(getName());
        }

        if (Objects.nonNull(getCountry())) {
            result.append(", ").append(getCountry().getDisplayName());
        }

        return result.toString();
    }
}
