package com.xor.holdall.data.model.productrequest;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Entity
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "productName", "productDescription",
        "expectedPrice", "createdBy.firstName", "createdBy.username",
        "createdBy.mobileNo" }, defaultSortProperties = {
                "creationDate" }, defaultSortDirection = Direction.DESC)
public class ProductRequest extends AuditableEntity {

    @NotNull
    @NotBlank
    private String productName = "";

    @NotNull
    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String productDescription = "";

    @NotNull
    private String imagePath = "";

    @NotNull
    private Double expectedPrice = 0d;

    public String getProductName() {
        return this.productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductDescription() {
        return this.productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public String getImagePath() {
        return this.imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Double getExpectedPrice() {
        return this.expectedPrice;
    }

    public void setExpectedPrice(Double expectedPrice) {
        this.expectedPrice = expectedPrice;
    }

}
