package com.xor.holdall.data.model.postal;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AbstractEntity;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Sort;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Objects;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"level"},
        defaultSortProperties = {"level"}, defaultSortDirection = Sort.Direction.ASC)
public class PostalLevel extends AbstractEntity {

    @NotBlank
    private String level;

    @NotNull
    @ManyToOne
    private PostalDistrict district;

    public PostalLevel() {
    }

    public PostalLevel(String level, PostalDistrict district) {
        this.level = level;
        this.district = district;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public PostalDistrict getDistrict() {
        return district;
    }

    public void setDistrict(PostalDistrict district) {
        this.district = district;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();

        if (StringUtils.isNotBlank(getLevel())) {
            result.append(getLevel());
        }

        if (Objects.nonNull(getDistrict())) {
            result.append(", ").append(getDistrict().toString());
        }


        return result.toString();
    }
}
