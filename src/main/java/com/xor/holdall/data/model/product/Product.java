package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.CommentableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.masters.*;
import com.xor.holdall.data.model.seodetails.SEODetails;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Sort.Direction;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@SoftDeleteAndFetch
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = {"name", "nameVN", "sku",
        "hsnCode", "barcode"}, defaultSortProperties = {
        "creationDate"}, defaultSortDirection = Direction.DESC)
@Inheritance(strategy = InheritanceType.JOINED)
@JsonIgnoreProperties({"createdBy", "lastModifiedBy", "restConnectionData"})
public class Product extends CommentableEntity {

    @NotBlank(message = "Please enter product name")
    @Nonnull
    @Column(name = "product_name")
    private String name;

    @Nonnull
    @Column(name = "product_name_vn")
    private String nameVN;

    @Nonnull
    @Embedded
    private SEODetails seoDetails = new SEODetails();

    @NotBlank(message = "Please enter product SKU")
    @Nonnull
    @Column(name = "product_sku")
    private String sku = "";

    @Nonnull
    @Column(name = "product_barcode")
    private String barcode = "";

    @Nullable
    @ManyToOne
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @Nonnull
    // @NotBlank(message = "Please enter description")
    @Column(name = "product_description", columnDefinition = "text")
    private String description = "";

    @ElementCollection
    private List<ProductDescription> descriptions;

    @Nonnull
    @NotNull
    @Embedded
    private ProductPrice price = new ProductPrice();

    @Nonnull
    @NotNull
    private double lastPurchasePrice = 0;

    @Nonnull
    @NotNull(message = "Please select unit")
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unit_id", nullable = false)
    private ProductUnit productUnit;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "app_media_id")
    private AppMedia featuredImage;

    @Nonnull
    @ManyToMany
    @JoinTable(name = "product_img_gallery", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "media_id"))
    private List<AppMedia> imgGallery = new ArrayList<>();

    @Nonnull
    @ManyToMany
    @JoinTable(name = "product_size_guides", joinColumns = @JoinColumn(name = "product_id"), inverseJoinColumns = @JoinColumn(name = "media_id"))
    private List<AppMedia> sizeGuide = new ArrayList<>();

    private ShippingDetails shippingDetails = new ShippingDetails();

    @Nonnull
    @Column(name = "product_hsn")
    private String hsnCode = "";

    @Nonnull
    @NotNull
    @Column(nullable = false)
    private Double soldTill = 0d;

    @Nonnull
    @NotNull(message = "Please select product category")
    // @NotEmpty(message = "Please select product categories")
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "product_categories", joinColumns = {@JoinColumn(name = "product_id")}, inverseJoinColumns = {
            @JoinColumn(name = "product_category_id")})
    private Set<ProductCategory> productCategory = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "product_opening_stock", joinColumns = {@JoinColumn(name = "product_id")})
    private Set<WarehouseOpeningStock> openingStock = new HashSet<>();

    private Double maxQuantitySingleOrder = 0d;

    @Nonnull
    private boolean featured = false;

    @Nonnull
    private boolean hotProduct = false;

    @Nonnull
    @Column(nullable = false, columnDefinition = "bit(1) default 0")
    private boolean nonExchangeable = false;

    @Embedded
    @Nonnull
    @NotNull
    private BackOrderDetails backOrderDetails = new BackOrderDetails();

    @JsonView(JsonDataView.Internal.class)
    private LocalDateTime lastInventoryUpdate = LocalDateTime.now();

    private boolean hasVariations = false;

    @Transient
    @JsonProperty("categoryStr")
    private String categoryStr = "";

    @Transient
    @JsonProperty("categoryStrVN")
    private String categoryStrVN = "";

    @Transient
    @JsonProperty("availableStock")
    private Double availableStock;

    @Transient
    @JsonProperty("committedStock")
    private Double committedStock = 0d;

    @Transient
    @JsonProperty("stockInHand")
    private Double stockInHand = 0d;

    @Transient
    @JsonProperty("stockDamaged")
    private Double stockDamaged = 0d;

    @Transient
    @JsonProperty("stockMissing")
    private Double stockMissing = 0d;

    @Transient
    @JsonProperty("totalSold")
    private Double totalSold = 0d;

    @Transient
    @JsonProperty("totalSoldOnlineOrder")
    private Double totalSoldOnlineOrder = 0d;

    @Transient
    @JsonProperty("totalSoldInvoice")
    private Double totalSoldInvoice = 0d;

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameVN() {
        return nameVN;
    }

    public void setNameVN(String nameVN) {
        this.nameVN = nameVN;
    }

    public SEODetails getSeoDetails() {
        return seoDetails;
    }

    public void setSeoDetails(SEODetails seoDetails) {
        this.seoDetails = seoDetails;
    }

    public String getSku() {
        return this.sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    @Nullable
    public Brand getBrand() {
        return brand;
    }

    public void setBrand(@Nullable Brand brand) {
        this.brand = brand;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ProductDescription> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<ProductDescription> descriptions) {
        this.descriptions = descriptions;
    }

    public ProductPrice getPrice() {
        return this.price;
    }

    public void setPrice(ProductPrice price) {
        this.price = price;
    }

    public double getLastPurchasePrice() {
        return lastPurchasePrice;
    }

    public void setLastPurchasePrice(double lastPurchasePrice) {
        this.lastPurchasePrice = lastPurchasePrice;
    }

    public ProductUnit getProductUnit() {
        return this.productUnit;
    }

    public void setProductUnit(ProductUnit productUnit) {
        this.productUnit = productUnit;
    }

    public AppMedia getFeaturedImage() {
        return this.featuredImage;
    }

    public void setFeaturedImage(AppMedia featuredImage) {
        this.featuredImage = featuredImage;
    }

    public List<AppMedia> getImgGallery() {
        return imgGallery;
    }

    public void setImgGallery(List<AppMedia> imgGallery) {
        this.imgGallery = imgGallery;
    }

    public List<AppMedia> getSizeGuide() {
        return this.sizeGuide;
    }

    public void setSizeGuide(List<AppMedia> sizeGuide) {
        this.sizeGuide = sizeGuide;
    }

    public ShippingDetails getShippingDetails() {
        return this.shippingDetails;
    }

    public void setShippingDetails(ShippingDetails shippingDetails) {
        this.shippingDetails = shippingDetails;
    }

    public String getHsnCode() {
        return this.hsnCode;
    }

    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }

    public Set<ProductCategory> getProductCategory() {
        return this.productCategory;
    }

    public void setProductCategory(Set<ProductCategory> productCategory) {
        this.productCategory = productCategory;
        this.setCategoryStr(getProductCategoriesStr());
    }

    public String getProductCategoriesStr() {
        if (CollectionUtils.isEmpty(this.productCategory)) {
            return "NA";
        }

        StringBuilder result = new StringBuilder();
        Iterator<ProductCategory> iterator = this.productCategory.iterator();
        while (iterator.hasNext()) {
            ProductCategory next = iterator.next();
            result.append(next.getCategory());
            if (iterator.hasNext()) {
                result.append(", ");
            }
        }

        return result.toString();
    }

    public String getProductCategoriesStrVN() {
        if (CollectionUtils.isEmpty(this.productCategory)) {
            return "NA";
        }

        StringBuilder result = new StringBuilder();
        Iterator<ProductCategory> iterator = this.productCategory.iterator();
        while (iterator.hasNext()) {
            ProductCategory next = iterator.next();
            result.append(next.getCategoryVN());
            if (iterator.hasNext()) {
                result.append(", ");
            }
        }

        return result.toString();
    }

    public String getCategoryStr() {
        return this.getProductCategoriesStr();
    }

    public void setCategoryStr(String categoryStr) {
        this.categoryStr = categoryStr;
    }

    public String getCategoryStrVN() {
        return this.getProductCategoriesStrVN();
    }

    public Set<WarehouseOpeningStock> getOpeningStock() {
        return openingStock;
    }

    public void setOpeningStock(Set<WarehouseOpeningStock> openingStock) {
        this.openingStock = openingStock;
    }

    public Double getMaxQuantitySingleOrder() {
        return maxQuantitySingleOrder;
    }

    public void setMaxQuantitySingleOrder(Double maxQuantitySingleOrder) {
        this.maxQuantitySingleOrder = maxQuantitySingleOrder;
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

    public boolean isNonExchangeable() {
        return this.nonExchangeable;
    }

    public boolean getNonExchangeable() {
        return this.nonExchangeable;
    }

    public void setNonExchangeable(boolean nonExchangeable) {
        this.nonExchangeable = nonExchangeable;
    }

    public Double getSoldTill() {
        return this.soldTill;
    }

    public void setSoldTill(Double soldTill) {
        this.soldTill = soldTill;
    }

    public BackOrderDetails getBackOrderDetails() {
        return this.backOrderDetails;
    }

    public void setBackOrderDetails(BackOrderDetails backOrderDetails) {
        this.backOrderDetails = backOrderDetails;
    }

    public LocalDateTime getCreationDate() {
        return this.creationDate;
    }

    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDateTime getLastModifiedDate() {
        return this.lastModifiedDate;
    }

    public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    public LocalDateTime getLastInventoryUpdate() {
        return this.lastInventoryUpdate;
    }

    public void setLastInventoryUpdate(LocalDateTime lastInventoryUpdate) {
        this.lastInventoryUpdate = lastInventoryUpdate;
    }

    public boolean isHasVariations() {
        return hasVariations;
    }

    public void setHasVariations(boolean hasVariations) {
        this.hasVariations = hasVariations;
    }

    public Double getAvailableStock() {
        return Objects.isNull(this.availableStock) ? 0d : this.availableStock;
    }

    public void setAvailableStock(Double availableStock) {
        this.availableStock = availableStock;
    }

    public Double getCommittedStock() {
        return this.committedStock;
    }

    public void setCommittedStock(Double committedStock) {
        this.committedStock = committedStock;
    }

    public Double getStockInHand() {
        return stockInHand;
    }

    public void setStockInHand(Double stockInHand) {
        this.stockInHand = stockInHand;
    }

    public Double getStockDamaged() {
        return stockDamaged;
    }

    public void setStockDamaged(Double stockDamaged) {
        this.stockDamaged = stockDamaged;
    }

    public Double getStockMissing() {
        return stockMissing;
    }

    public void setStockMissing(Double stockMissing) {
        this.stockMissing = stockMissing;
    }

    public Double getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(Double totalSold) {
        this.totalSold = totalSold;
    }

    public Double getTotalSoldOnlineOrder() {
        return totalSoldOnlineOrder;
    }

    public void setTotalSoldOnlineOrder(Double totalSoldOnlineOrder) {
        this.totalSoldOnlineOrder = totalSoldOnlineOrder;
    }

    public Double getTotalSoldInvoice() {
        return totalSoldInvoice;
    }

    public void setTotalSoldInvoice(Double totalSoldInvoice) {
        this.totalSoldInvoice = totalSoldInvoice;
    }
}