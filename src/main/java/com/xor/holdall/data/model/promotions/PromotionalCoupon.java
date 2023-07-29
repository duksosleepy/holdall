package com.xor.holdall.data.model.promotions;


import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.annotations.validation.GWNoDuplication;
import com.xor.groundwork.domain.model.entities.ApprovableEntity;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.customer.Customer;
import org.springframework.data.domain.Sort;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"couponCode"}, defaultSortProperties = {
        "id"}, defaultSortDirection = Sort.Direction.ASC)
public class PromotionalCoupon extends AuditableEntity {

    @NotNull
    private String promotionName;

    @GWNoDuplication(message = "Coupon with this code already exists")
    @NotNull
    @NotBlank
    private String couponCode;

    @Nonnull
    @NotNull
    @Min(value = 1, message = "Please enter discount min value 1")
    @Max(value = 100, message = "Please enter discount max value 100")
    private Double discount;

    @Nonnull
    @NotNull
    @Max(value = Long.MAX_VALUE, message = "Please enter max discount amount")
    private Double maxDiscountAmount = -1d;

    @NotNull
    @Max(value = Long.MAX_VALUE, message = "Please enter max usage")
    private int maxUsage = -1;

    private boolean newCustomerOnly;

    private boolean allCustomers = true;

    @Nullable
    @ManyToMany
    @JoinTable(name = "promotinal_coupon_customer", joinColumns = @JoinColumn(name = "coupon_id", referencedColumnName = "id"))
    private Set<Customer> customers = new HashSet<>();

    private boolean allProducts = true;

    @Nullable
    @ManyToMany
    @JoinTable(name = "promotinal_coupon_products", joinColumns = @JoinColumn(name = "coupon_id", referencedColumnName = "id"))
    private Set<Product> products = new HashSet<>();

    @Nullable
    private LocalDate startDate;

    @Nullable
    private LocalDate endDate;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "promotion_img_id")
    private AppMedia promotionImage;

    @Column(columnDefinition = "text default ''")
    private String promotionContent;


    public String getPromotionName() {
        return promotionName;
    }

    public void setPromotionName(String promotionName) {
        this.promotionName = promotionName;
    }

    private boolean showOverlayText = true;

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    @Nonnull
    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(@Nonnull Double discount) {
        this.discount = discount;
    }

    @Nonnull
    public Double getMaxDiscountAmount() {
        return maxDiscountAmount;
    }

    public void setMaxDiscountAmount(@Nonnull Double maxDiscountAmount) {
        this.maxDiscountAmount = maxDiscountAmount;
    }

    public int getMaxUsage() {
        return maxUsage;
    }

    public void setMaxUsage(int maxUsage) {
        this.maxUsage = maxUsage;
    }

    public boolean isNewCustomerOnly() {
        return newCustomerOnly;
    }

    public void setNewCustomerOnly(boolean newCustomerOnly) {
        this.newCustomerOnly = newCustomerOnly;
    }

    public boolean isAllCustomers() {
        return allCustomers;
    }

    public void setAllCustomers(boolean allCustomers) {
        this.allCustomers = allCustomers;
    }

    @Nullable
    public Set<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(@Nullable Set<Customer> customers) {
        this.customers = customers;
    }

    public boolean isAllProducts() {
        return allProducts;
    }

    public void setAllProducts(boolean allProducts) {
        this.allProducts = allProducts;
    }

    @Nullable
    public Set<Product> getProducts() {
        return products;
    }

    public void setProducts(@Nullable Set<Product> products) {
        this.products = products;
    }

    @Nullable
    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(@Nullable LocalDate startDate) {
        this.startDate = startDate;
    }

    @Nullable
    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(@Nullable LocalDate endDate) {
        this.endDate = endDate;
    }

    @Nullable
    public AppMedia getPromotionImage() {
        return promotionImage;
    }

    public void setPromotionImage(@Nullable AppMedia promotionImage) {
        this.promotionImage = promotionImage;
    }

    public boolean isShowOverlayText() {
        return showOverlayText;
    }

    public void setShowOverlayText(boolean showOverlayText) {
        this.showOverlayText = showOverlayText;
    }

    public String getPromotionContent() {
        return promotionContent;
    }

    public void setPromotionContent(String promotionContent) {
        this.promotionContent = promotionContent;
    }
}
