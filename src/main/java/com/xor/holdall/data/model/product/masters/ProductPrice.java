package com.xor.holdall.data.model.product.masters;

import javax.annotation.Nonnull;
import javax.persistence.Embeddable;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Embeddable
public class ProductPrice implements Serializable {

    @Nonnull
    @NotNull(message = "Please enter sale price")
    @Min(10)
    private Double salePrice = 0d;

    @Nonnull
    @NotNull(message = "Please enter price")
    @Min(10)
    private Double price = 0d;

    @NotNull(message = "Please select tax class")
    @Nonnull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tax_class_id", nullable = false)
    private TaxClass taxClass;

    public Double getSalePrice() {
        return this.salePrice;
    }

    public void setSalePrice(Double salePrice) {
        this.salePrice = salePrice;
    }

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public TaxClass getTaxClass() {
        return this.taxClass;
    }

    public void setTaxClass(TaxClass taxClass) {
        this.taxClass = taxClass;
    }
}
