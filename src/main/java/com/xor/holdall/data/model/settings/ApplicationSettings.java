package com.xor.holdall.data.model.settings;


import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.AuditableEntity;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.TaxClass;
import org.springframework.data.domain.Sort;

import javax.annotation.Nullable;
import javax.persistence.Entity;
import javax.persistence.OneToOne;
import javax.validation.constraints.Min;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"creationDate"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Sort.Direction.DESC)
public class ApplicationSettings extends AuditableEntity {
    @Nullable
    @OneToOne
    private ProductUnit defaultUnit;

    @Nullable
    @OneToOne
    private TaxClass defaultTaxClass;

    @Nullable
    @OneToOne
    private DispatchCarrier defaultDispatchCarrier;

    private String defaultDescriptionTitle = "Product Description";

    private boolean showSystemGeneratedNewArrivalsProductSlider = false;
    private boolean showSystemGeneratedTopSellingProductSlider = false;
    private boolean showFeaturedProductSlider = false;

    @Min(value = 1, message = "Please enter valid value for Low stock threshold (minimum 1)")
    private int lowStockThreshold = 20;

    private boolean enableLoyaltyProgram = false;

    private Double loyaltyPointsConversionForCustomer;

    private Double loyaltyPointsConversionForAgency;
    private Double maxLoyaltyPointsRedemptionSingleOrderCustomer;

    private Double loyaltyPointsRedemptionConversionForCustomer;

    private Double loyaltyPointsRedemptionConversionForAgency;

    private Double maxLoyaltyPointsRedemptionSingleOrderAgency;

    @Nullable
    public ProductUnit getDefaultUnit() {
        return defaultUnit;
    }

    public void setDefaultUnit(@Nullable ProductUnit defaultUnit) {
        this.defaultUnit = defaultUnit;
    }

    @Nullable
    public TaxClass getDefaultTaxClass() {
        return defaultTaxClass;
    }

    public void setDefaultTaxClass(@Nullable TaxClass defaultTaxClass) {
        this.defaultTaxClass = defaultTaxClass;
    }

    @Nullable
    public DispatchCarrier getDefaultDispatchCarrier() {
        return defaultDispatchCarrier;
    }

    public void setDefaultDispatchCarrier(@Nullable DispatchCarrier defaultDispatchCarrier) {
        this.defaultDispatchCarrier = defaultDispatchCarrier;
    }

    public String getDefaultDescriptionTitle() {
        return defaultDescriptionTitle;
    }

    public void setDefaultDescriptionTitle(String defaultDescriptionTitle) {
        this.defaultDescriptionTitle = defaultDescriptionTitle;
    }

    public boolean isShowSystemGeneratedNewArrivalsProductSlider() {
        return showSystemGeneratedNewArrivalsProductSlider;
    }

    public void setShowSystemGeneratedNewArrivalsProductSlider(boolean showSystemGeneratedNewArrivalsProductSlider) {
        this.showSystemGeneratedNewArrivalsProductSlider = showSystemGeneratedNewArrivalsProductSlider;
    }

    public boolean isShowSystemGeneratedTopSellingProductSlider() {
        return showSystemGeneratedTopSellingProductSlider;
    }

    public void setShowSystemGeneratedTopSellingProductSlider(boolean showSystemGeneratedTopSellingProductSlider) {
        this.showSystemGeneratedTopSellingProductSlider = showSystemGeneratedTopSellingProductSlider;
    }

    public boolean isShowFeaturedProductSlider() {
        return showFeaturedProductSlider;
    }

    public void setShowFeaturedProductSlider(boolean showFeaturedProductSlider) {
        this.showFeaturedProductSlider = showFeaturedProductSlider;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    public void setLowStockThreshold(int lowStockThreshold) {
        this.lowStockThreshold = lowStockThreshold;
    }

    public boolean isEnableLoyaltyProgram() {
        return enableLoyaltyProgram;
    }

    public void setEnableLoyaltyProgram(boolean enableLoyaltyProgram) {
        this.enableLoyaltyProgram = enableLoyaltyProgram;
    }

    public Double getLoyaltyPointsConversionForCustomer() {
        return loyaltyPointsConversionForCustomer;
    }

    public void setLoyaltyPointsConversionForCustomer(Double loyaltyPointsConversionForCustomer) {
        this.loyaltyPointsConversionForCustomer = loyaltyPointsConversionForCustomer;
    }

    public Double getLoyaltyPointsConversionForAgency() {
        return loyaltyPointsConversionForAgency;
    }

    public void setLoyaltyPointsConversionForAgency(Double loyaltyPointsConversionForAgency) {
        this.loyaltyPointsConversionForAgency = loyaltyPointsConversionForAgency;
    }

    public Double getMaxLoyaltyPointsRedemptionSingleOrderCustomer() {
        return maxLoyaltyPointsRedemptionSingleOrderCustomer;
    }

    public void setMaxLoyaltyPointsRedemptionSingleOrderCustomer(Double maxLoyaltyPointsRedemptionSingleOrderCustomer) {
        this.maxLoyaltyPointsRedemptionSingleOrderCustomer = maxLoyaltyPointsRedemptionSingleOrderCustomer;
    }

    public Double getLoyaltyPointsRedemptionConversionForCustomer() {
        return loyaltyPointsRedemptionConversionForCustomer;
    }

    public void setLoyaltyPointsRedemptionConversionForCustomer(Double loyaltyPointsRedemptionConversionForCustomer) {
        this.loyaltyPointsRedemptionConversionForCustomer = loyaltyPointsRedemptionConversionForCustomer;
    }

    public Double getLoyaltyPointsRedemptionConversionForAgency() {
        return loyaltyPointsRedemptionConversionForAgency;
    }

    public void setLoyaltyPointsRedemptionConversionForAgency(Double loyaltyPointsRedemptionConversionForAgency) {
        this.loyaltyPointsRedemptionConversionForAgency = loyaltyPointsRedemptionConversionForAgency;
    }

    public Double getMaxLoyaltyPointsRedemptionSingleOrderAgency() {
        return maxLoyaltyPointsRedemptionSingleOrderAgency;
    }

    public void setMaxLoyaltyPointsRedemptionSingleOrderAgency(Double maxLoyaltyPointsRedemptionSingleOrderAgency) {
        this.maxLoyaltyPointsRedemptionSingleOrderAgency = maxLoyaltyPointsRedemptionSingleOrderAgency;
    }
}