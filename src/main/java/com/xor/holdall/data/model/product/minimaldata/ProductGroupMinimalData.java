package com.xor.holdall.data.model.product.minimaldata;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Objects;

public class ProductGroupMinimalData {
    @Nonnull
    private Long id;

    @Nonnull
    private AppMedia featuredImage;

    @Nonnull
    private String name;

    @Nonnull
    private boolean hasStock;

    @Nonnull
    private boolean hasVariations;

    @Nonnull
    private Double discount;

    @Nonnull
    private Double minPrice;

    @Nonnull
    private Double maxPrice;

    @Nonnull
    private Double minSalePrice;

    @Nonnull
    private Double maxSalePrice;

    @Nonnull
    private boolean allowBackOrders = false;

    @Nonnull
    private boolean featured = false;

    @Nonnull
    private boolean hotProduct = false;

    @Nonnull
    private String categoryStr = "";

    public ProductGroupMinimalData(ProductGroup fromGroup, long warehouseId, InventoryTransactionRepository transactionRepository) {
        fromGroup = EComAppUtils.setAvailableInventoryToProductGroup(fromGroup, warehouseId, transactionRepository);
        if (Objects.isNull(fromGroup)) {
            return;
        }

        this.id = fromGroup.getId();
        this.featuredImage = fromGroup.getFeaturedImage();
        this.name = fromGroup.getName();
        this.hasStock = this.calculateHasStock(fromGroup);
        this.hasVariations = CollectionUtils.isNotEmpty(fromGroup.getVariations());
        this.discount = 0d;
        this.minPrice = calculateMinPrice(fromGroup);
        this.maxPrice = calculateMaxPrice(fromGroup);
        this.minSalePrice = calculateMinSalePrice(fromGroup);
        this.maxSalePrice = calculateMaxSalePrice(fromGroup);
        this.allowBackOrders = isAvailableForBackOrder(fromGroup);
        this.featured = fromGroup.isFeatured();
        this.hotProduct = fromGroup.isHotProduct();
        this.categoryStr = fromGroup.getCategoryStr();
    }

    private boolean isAvailableForBackOrder(ProductGroup product) {
        var hasVariations = CollectionUtils.isNotEmpty(product.getVariations());

        if (hasVariations) {
            for (ProductVariation variation : product.getVariations()) {
                if (variation.getBackOrderDetails().getAllowBackOrders()) {
                    if (variation.getBackOrderDetails().getAllowAllUsers()) {
                        return true;
                    }

                    if (SecurityUtils.isUserLoggedIn()) {
                        for (AppUser orderDetails : variation.getBackOrderDetails().getBackOrderAllowedList()) {
                            if (Objects.equals(SecurityUtils.getCurrentAppUser().getId(), orderDetails.getId())) {
                                return true;

                            }
                        }

                    }
                }
            }
            return false;
        }

        if (product.getBackOrderDetails().getAllowBackOrders()) {
            if (product.getBackOrderDetails().getAllowAllUsers()) {
                return true;
            }

            if (SecurityUtils.isUserLoggedIn()) {
                for (AppUser orderDetails : product.getBackOrderDetails().getBackOrderAllowedList()) {
                    if (Objects.equals(SecurityUtils.getCurrentAppUser().getId(), orderDetails.getId())) {
                        return true;

                    }
                }

            }
            return false;
        }

        return false;
    }

    private boolean calculateHasStock(ProductGroup fromGroup) {
        if (CollectionUtils.isNotEmpty(fromGroup.getVariations())) {
            for (ProductVariation variation : fromGroup.getVariations()) {
                if (variation.getAvailableStock() > 0d) {
                    return true;
                }
            }

            return false;
        }

        return fromGroup.getAvailableStock() > 0;

    }

    private Double calculateMaxPrice(ProductGroup fromGroup) {

        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return fromGroup.getPrice().getPrice();
        }

        var maxPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            if (maxPrice < variation.getPrice().getPrice()) {
                maxPrice = variation.getPrice().getPrice();
            }
        }

        return maxPrice;
    }

    private Double calculateMinPrice(ProductGroup fromGroup) {
        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return fromGroup.getPrice().getPrice();
        }

        var minPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            if (minPrice == 0 || minPrice > variation.getPrice().getPrice()) {
                minPrice = variation.getPrice().getPrice();
            }
        }

        return minPrice;
    }

    private Double calculateMaxSalePrice(ProductGroup fromGroup) {

        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return fromGroup.getPrice().getPrice();
        }

        var maxPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            if (maxPrice < variation.getPrice().getPrice()) {
                maxPrice = variation.getPrice().getPrice();
            }
        }

        return maxPrice;
    }

    private Double calculateMinSalePrice(ProductGroup fromGroup) {
        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return fromGroup.getPrice().getPrice();
        }

        var minPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            if (minPrice == 0 || minPrice > variation.getPrice().getPrice()) {
                minPrice = variation.getPrice().getPrice();
            }
        }

        return minPrice;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppMedia getFeaturedImage() {
        return this.featuredImage;
    }

    public void setFeaturedImage(AppMedia featuredImage) {
        this.featuredImage = featuredImage;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isHasStock() {
        return this.hasStock;
    }

    public boolean getHasStock() {
        return this.hasStock;
    }

    public void setHasStock(boolean hasStock) {
        this.hasStock = hasStock;
    }

    public boolean isHasVariations() {
        return this.hasVariations;
    }

    public boolean getHasVariations() {
        return this.hasVariations;
    }

    public void setHasVariations(boolean hasVariations) {
        this.hasVariations = hasVariations;
    }

    public Double getDiscount() {
        return this.discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getMinPrice() {
        return this.minPrice;
    }

    public void setMinPrice(Double minPrice) {
        this.minPrice = minPrice;
    }

    public Double getMaxPrice() {
        return this.maxPrice;
    }

    public void setMaxPrice(Double maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Double getMinSalePrice() {
        return this.minSalePrice;
    }

    public void setMinSalePrice(Double minSalePrice) {
        this.minSalePrice = minSalePrice;
    }

    public Double getMaxSalePrice() {
        return this.maxSalePrice;
    }

    public void setMaxSalePrice(Double maxSalePrice) {
        this.maxSalePrice = maxSalePrice;
    }

    public boolean isAllowBackOrders() {
        return this.allowBackOrders;
    }

    public boolean getAllowBackOrders() {
        return this.allowBackOrders;
    }

    public void setAllowBackOrders(boolean allowBackOrders) {
        this.allowBackOrders = allowBackOrders;
    }

    public boolean isFeatured() {
        return this.featured;
    }

    public boolean getFeatured() {
        return this.featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isHotProduct() {
        return this.hotProduct;
    }

    public boolean getHotProduct() {
        return this.hotProduct;
    }

    public void setHotProduct(boolean hotProduct) {
        this.hotProduct = hotProduct;
    }

    public String getCategoryStr() {
        return this.categoryStr;
    }

    public void setCategoryStr(String categoryStr) {
        this.categoryStr = categoryStr;
    }

}