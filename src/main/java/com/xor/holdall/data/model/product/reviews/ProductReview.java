package com.xor.holdall.data.model.product.reviews;

import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.customer.Customer;
import dev.hilla.Nonnull;
import org.springframework.data.domain.Sort.Direction;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotBlank;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {
        "fromCustomer.firstName", "fromCustomer.username" }, defaultSortProperties = {
                "creationDate" }, defaultSortDirection = Direction.DESC)
public class ProductReview extends AuditableEntity {

    @Nonnull
    @NotBlank
    @Column(columnDefinition = "text default ''")
    private String review = "";

    @Nonnull
    private Double rating = 1d;

    @Nonnull
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer fromCustomer;

    @Nonnull
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product forProduct;

    public String getReview() {
        return review;
    }

    public void setReview(String review) {
        this.review = review;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public Customer getFromCustomer() {
        return fromCustomer;
    }

    public void setFromCustomer(Customer fromCustomer) {
        this.fromCustomer = fromCustomer;
    }

    public Product getForProduct() {
        return forProduct;
    }

    public void setForProduct(Product forProduct) {
        this.forProduct = forProduct;
    }
}
