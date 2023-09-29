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
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"wardName", "wardCode"},
        defaultSortProperties = {"wardCode"}, defaultSortDirection = Sort.Direction.ASC)
public class PostalWard extends AbstractEntity {

    @NotBlank
    private String wardName;

    @NotBlank
    private String wardCode;

    @NotNull
    @ManyToOne
    private PostalDistrict district;

    @Transient
    @JsonProperty("wardWithCode")
    private String wardWithCode;

    @Transient
    @JsonProperty("stringValue")
    private String stringValue;

    @NotNull
    private String vnPostCode = "";

    public PostalWard() {
    }

    public PostalWard(String wardName, String wardCode, PostalDistrict district) {
        this.wardName = wardName;
        this.wardCode = wardCode;
        this.vnPostCode = wardCode;
        this.district = district;
    }

    public String getWardName() {
        return wardName;
    }

    public void setWardName(String wardName) {
        this.wardName = wardName;
    }

    public String getWardCode() {
        return wardCode;
    }

    public void setWardCode(String wardCode) {
        this.wardCode = wardCode;
    }

    public PostalDistrict getDistrict() {
        return district;
    }

    public void setDistrict(PostalDistrict district) {
        this.district = district;
    }

    public String getWardWithCode() {
        return getWardName() + " - " + getWardCode();
    }

    public void setWardWithCode(String wardWithCode) {
        this.wardWithCode = wardWithCode;
    }

    public String getStringValue() {
        return this.toString();
    }

    public void setStringValue(String stringValue) {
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

        if (StringUtils.isNotBlank(getWardName())) {
            result.append(getWardName());
        }

        if (Objects.nonNull(getDistrict())) {
            result.append(", ").append(getDistrict().toString());
        }

        return result.toString();
    }
}
