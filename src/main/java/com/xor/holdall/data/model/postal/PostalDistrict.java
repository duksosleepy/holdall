package com.xor.holdall.data.model.postal;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"},
        defaultSortProperties = {"name"}, defaultSortDirection = Sort.Direction.ASC)
public class PostalDistrict extends AbstractEntity {

    @NotBlank
    private String name;

    private String code;

    @NotNull
    @ManyToOne
    private PostalProvince province;

    @NotNull
    private String vnPostCode = "";

    public PostalDistrict() {
    }

    public PostalDistrict(String name, String code, PostalProvince province) {
        this.name = name;
        this.code = code;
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

    public PostalProvince getProvince() {
        return province;
    }

    public void setProvince(PostalProvince province) {
        this.province = province;
    }

    @JsonProperty("nameWithCode")
    public String getNameWithCode() {
        return getName() + " - " + getCode();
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

        if (Objects.nonNull(getProvince())) {
            result.append(", ").append(getProvince().toString());
        }


        return result.toString();
    }
}
