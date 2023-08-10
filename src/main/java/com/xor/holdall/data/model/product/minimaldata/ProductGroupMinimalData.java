package com.xor.holdall.data.model.product.minimaldata;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.product.attribute.ProductAttributeItemType;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ProductGroupMinimalData {
    @Nonnull
    List<@Nonnull ColorImagePathEntry> variationColors = new ArrayList<>();
    @Nonnull
    private Long id;
    @Nonnull
    private AppMedia featuredImage;
    @Nonnull
    private String name;
    @Nonnull
    private String nameVN;
    @Nonnull
    private boolean hasStock;
    @Nonnull
    private boolean hasVariations;
    @Nonnull
    private Double discount;
    @Nonnull
    private Double minOldPrice;
    @Nonnull
    private Double maxOldPrice;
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
    @Nonnull
    private String categoryStrVN = "";
    @Nonnull
    private String brandStr = "";
    @Nonnull
    private String brandStrVN = "";

    private Double averageRating = 0d;

    private Double totalReviews = 0d;

    @Nonnull
    private String permanentLink = "";

    public ProductGroupMinimalData(ProductGroup fromGroup) {
        if (Objects.isNull(fromGroup)) {
            return;
        }

        this.id = fromGroup.getId();
        this.featuredImage = fromGroup.getFeaturedImage();
        this.name = fromGroup.getName();
        this.hasStock = this.calculateHasStock(fromGroup);
        this.hasVariations = CollectionUtils.isNotEmpty(fromGroup.getVariations());
        this.discount = calculateMaxDiscount(fromGroup);
        this.minOldPrice = calculateMinOldPrice(fromGroup);
        this.maxOldPrice = calculateMaxOldPrice(fromGroup);
        this.minSalePrice = calculateMinPrice(fromGroup);
        this.maxSalePrice = calculateMaxPrice(fromGroup);
        this.allowBackOrders = isAvailableForBackOrder(fromGroup);
        this.featured = fromGroup.isFeatured();
        this.hotProduct = fromGroup.isHotProduct();
        this.categoryStr = fromGroup.getCategoryStr();
        this.brandStr = Objects.nonNull(fromGroup.getBrand()) ? fromGroup.getBrand().getBrandName() : "NA";
        this.permanentLink = fromGroup.getSeoDetails().getPermanentLink();
        var ratingData = EComAppUtils.getProductAverageRating(fromGroup.getId());
        this.averageRating = ratingData[0];
        this.totalReviews = ratingData[1];

        this.nameVN = fromGroup.getNameVN();
        this.categoryStrVN = fromGroup.getCategoryStrVN();
        this.brandStrVN = Objects.nonNull(fromGroup.getBrand()) ? fromGroup.getBrand().getBrandNameVN() : "NA";

        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            this.variationColors = Collections.emptyList();
        }

        for (var variation :
                fromGroup.getVariations()) {
            variation.getAttributeItems().forEach(item -> {
                if (Objects.equals(item.getAttributeItemType(), ProductAttributeItemType.COLOR)) {
                    String featuredPath = "";
                    if (Objects.nonNull(variation.getFeaturedImage())) {
                        featuredPath = variation.getFeaturedImage().getMediaPath();
                    }

                    var entry = new ColorImagePathEntry(item.getTypeValue(), featuredPath);

                    boolean alreadyContains = false;
                    for (ColorImagePathEntry variationColor : this.variationColors) {
                        if (StringUtils.equals(variationColor.getItemColor(), item.getTypeValue())) {
                            alreadyContains = true;
                            break;
                        }
                    }

                    if (!alreadyContains) {
                        this.variationColors.add(entry);
                    }
                }
            });
        }


    }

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
        this.discount = calculateMaxDiscount(fromGroup);
        this.minOldPrice = calculateMinOldPrice(fromGroup);
        this.maxOldPrice = calculateMaxOldPrice(fromGroup);
        this.minSalePrice = calculateMinPrice(fromGroup);
        this.maxSalePrice = calculateMaxPrice(fromGroup);
        this.allowBackOrders = isAvailableForBackOrder(fromGroup);
        this.featured = fromGroup.isFeatured();
        this.hotProduct = fromGroup.isHotProduct();
        this.categoryStr = fromGroup.getCategoryStr();
        this.brandStr = Objects.nonNull(fromGroup.getBrand()) ? fromGroup.getBrand().getBrandName() : "NA";
        this.permanentLink = fromGroup.getSeoDetails().getPermanentLink();
        var ratingData = EComAppUtils.getProductAverageRating(fromGroup.getId());
        this.averageRating = ratingData[0];
        this.totalReviews = ratingData[1];

        this.nameVN = fromGroup.getNameVN();
        this.categoryStrVN = fromGroup.getCategoryStrVN();
        this.brandStrVN = Objects.nonNull(fromGroup.getBrand()) ? fromGroup.getBrand().getBrandNameVN() : "NA";

        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            this.variationColors = Collections.emptyList();
        }

        for (var variation :
                fromGroup.getVariations()) {
            variation.getAttributeItems().forEach(item -> {
                if (Objects.equals(item.getAttributeItemType(), ProductAttributeItemType.COLOR)) {
                    String featuredPath = "";
                    if (Objects.nonNull(variation.getFeaturedImage())) {
                        featuredPath = variation.getFeaturedImage().getMediaPath();
                    }

                    var entry = new ColorImagePathEntry(item.getTypeValue(), featuredPath);

                    boolean alreadyContains = false;
                    for (ColorImagePathEntry variationColor : this.variationColors) {
                        if (StringUtils.equals(variationColor.getItemColor(), item.getTypeValue())) {
                            alreadyContains = true;
                            break;
                        }
                    }

                    if (!alreadyContains) {
                        this.variationColors.add(entry);
                    }
                }
            });
        }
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

    private Double calculateMaxDiscount(ProductGroup fromGroup) {
        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return getDiscount(fromGroup);
        }

        var maxDiscount = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            var discount = getDiscount(variation);
            if (maxDiscount < discount) {
                maxDiscount = discount;
            }
        }

        return maxDiscount;
    }

    public Double getDiscount(Product product) {
        var oldPrice = Objects.nonNull(product.getPrice().getOldPrice()) && product.getPrice().getOldPrice() > 0 ? product.getPrice().getOldPrice() : product.getPrice().getPrice();
        var difference = oldPrice - product.getPrice().getPrice();
        if (difference > 0) {
            return (1 - (product.getPrice().getPrice() / oldPrice)) * 100;
        }

        return 0d;
    }

    private Double calculateMaxOldPrice(ProductGroup fromGroup) {

        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return Objects.nonNull(fromGroup.getPrice().getOldPrice()) && fromGroup.getPrice().getOldPrice() > 0 ? fromGroup.getPrice().getOldPrice() : fromGroup.getPrice().getPrice();
        }

        var maxPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            var oldPrice = (Objects.nonNull(variation.getPrice().getOldPrice()) && variation.getPrice().getOldPrice() > 0) ? variation.getPrice().getOldPrice() : variation.getPrice().getPrice();
            if (maxPrice < oldPrice) {
                maxPrice = oldPrice;
            }
        }

        return maxPrice;
    }

    private Double calculateMinOldPrice(ProductGroup fromGroup) {
        if (CollectionUtils.isEmpty(fromGroup.getVariations())) {
            return Objects.nonNull(fromGroup.getPrice().getOldPrice()) && fromGroup.getPrice().getOldPrice() > 0 ? fromGroup.getPrice().getOldPrice() : fromGroup.getPrice().getPrice();
        }

        var minPrice = 0d;

        for (ProductVariation variation : fromGroup.getVariations()) {
            var oldPrice = (Objects.nonNull(variation.getPrice().getOldPrice()) && variation.getPrice().getOldPrice() > 0) ? variation.getPrice().getOldPrice() : variation.getPrice().getPrice();
            if (minPrice == 0 || minPrice > oldPrice) {
                minPrice = oldPrice;
            }
        }

        return minPrice;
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

    public List<ColorImagePathEntry> getVariationColors() {
        return variationColors;
    }

    public void setVariationColors(List<ColorImagePathEntry> variationColors) {
        this.variationColors = variationColors;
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

    public Double getMinOldPrice() {
        return this.minOldPrice;
    }

    public void setMinOldPrice(Double minOldPrice) {
        this.minOldPrice = minOldPrice;
    }

    public Double getMaxOldPrice() {
        return this.maxOldPrice;
    }

    public void setMaxOldPrice(Double maxOldPrice) {
        this.maxOldPrice = maxOldPrice;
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

    public String getBrandStr() {
        return brandStr;
    }

    public void setBrandStr(String brandStr) {
        this.brandStr = brandStr;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Double getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Double totalReviews) {
        this.totalReviews = totalReviews;
    }

    public String getPermanentLink() {
        return permanentLink;
    }

    public void setPermanentLink(String permanentLink) {
        this.permanentLink = permanentLink;
    }

    public String getNameVN() {
        return nameVN;
    }

    public void setNameVN(String nameVN) {
        this.nameVN = nameVN;
    }

    public String getCategoryStrVN() {
        return categoryStrVN;
    }

    public void setCategoryStrVN(String categoryStrVN) {
        this.categoryStrVN = categoryStrVN;
    }

    public String getBrandStrVN() {
        return brandStrVN;
    }

    public void setBrandStrVN(String brandStrVN) {
        this.brandStrVN = brandStrVN;
    }
}