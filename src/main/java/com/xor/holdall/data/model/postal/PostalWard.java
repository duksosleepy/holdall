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
    private PostalLevel level;

    @Transient
    @JsonProperty("wardWithCode")
    private String wardWithCode;

    @Transient
    @JsonProperty("stringValue")
    private String stringValue;


    public PostalWard() {
    }

    public PostalWard(String wardName, String wardCode, PostalLevel level) {
        this.wardName = wardName;
        this.wardCode = wardCode;
        this.level = level;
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

    public PostalLevel getLevel() {
        return level;
    }

    public void setLevel(PostalLevel level) {
        this.level = level;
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

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        if (StringUtils.isNotBlank(getWardName())) {
            result.append(getWardName()).append(StringUtils.isNotBlank(getWardCode()) ? " (" + getWardCode() + ")" : "");
        }

        if (Objects.nonNull(getLevel())) {
            result.append(", ").append(getLevel().toString());
        }

        return result.toString();
    }
}
