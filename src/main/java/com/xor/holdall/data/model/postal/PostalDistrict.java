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
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name"},
        defaultSortProperties = {"name"}, defaultSortDirection = Sort.Direction.ASC)
public class PostalDistrict extends AbstractEntity {

    @NotBlank
    private String name;

    @NotNull
    @ManyToOne
    private PostalProvince province;

    public PostalDistrict() {
    }

    public PostalDistrict(String name, PostalProvince province) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public PostalProvince getProvince() {
        return province;
    }

    public void setProvince(PostalProvince province) {
        this.province = province;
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
