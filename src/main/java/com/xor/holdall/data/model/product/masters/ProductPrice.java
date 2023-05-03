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
    @NotNull(message = "Please enter price")
    @Min(10)
    private Double price = 0d;

    @NotNull(message = "Please enter price")
    @Min(0)
    private Double oldPrice = 0d;

    @NotNull(message = "Please select tax class")
    @Nonnull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tax_class_id", nullable = false)
    private TaxClass taxClass;

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(Double oldPrice) {
        this.oldPrice = oldPrice;
    }

    public TaxClass getTaxClass() {
        return this.taxClass;
    }

    public void setTaxClass(TaxClass taxClass) {
        this.taxClass = taxClass;
    }
}