package com.xor.holdall.data.model.postal;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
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

    public PostalProvince() {
    }

    public PostalProvince(String name, String code, PostalCountry country) {
        this.name = name;
        this.code = code;
        this.country = country;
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

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        if (StringUtils.isNotBlank(getName())) {
            result.append(getName()).append(StringUtils.isNotBlank(getCode()) ? " (" + getCode() + ")" : "");
        }

        if (Objects.nonNull(getCountry())) {
            result.append(", ").append(getCountry().getDisplayName());
        }

        return result.toString();
    }
}
