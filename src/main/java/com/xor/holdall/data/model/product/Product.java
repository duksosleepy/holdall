package com.xor.holdall.data.model.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonView;
import com.xor.groundwork.annotations.gwsearch.GWSearch;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.annotations.sdaf.SoftDeleteAndFetch;
import com.xor.groundwork.domain.model.entities.CommentableEntity;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.holdall.data.model.HasRestConnectionExternalData;
import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.masters.ProductPrice;
import com.xor.holdall.data.model.product.masters.ProductUnit;
import com.xor.holdall.data.model.product.masters.ShippingDetails;
import com.xor.holdall.data.model.product.stocklog.StockLogEntry;
import com.xor.holdall.data.model.restapiconnection.RestConnectionExternalData;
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
@GWSearch(filterType = GWSearchFilterType.LIKE, filterProperties = { "name", "sku",
        "hsnCode" }, defaultSortProperties = {
                "creationDate" }, defaultSortDirection = Direction.DESC)
@Inheritance(strategy = InheritanceType.JOINED)
@JsonIgnoreProperties({ "createdBy", "lastModifiedBy", "restConnectionData" })
public class Product extends CommentableEntity implements HasRestConnectionExternalData {

    @NotBlank(message = "Please enter product name")
    @Nonnull
    @Column(name = "product_name")
    private String name;

    @NotBlank(message = "Please enter product SKU")
    @Nonnull
    @Column(name = "product_sku")
    private String sku = "";

    @Nonnull
    // @NotBlank(message = "Please enter description")
    @Column(name = "product_description", columnDefinition = "text")
    private String description = "";

    @Nonnull
    @NotNull
    @Embedded
    private ProductPrice price = new ProductPrice();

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
    @JoinTable(name = "product_categories", joinColumns = { @JoinColumn(name = "product_id") }, inverseJoinColumns = {
            @JoinColumn(name = "product_category_id") })
    private Set<ProductCategory> productCategory = new HashSet<>();

    @Nonnull
    private Double availableStock;

    @Nonnull
    private Double commitedStock = 0d;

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

    @Nullable
    @ManyToMany(cascade = CascadeType.ALL)
    @JoinTable(name = "product_external_data")
    @OrderBy("connection.id")
    private Set<RestConnectionExternalData> restConnectionData = new HashSet<>();

    @JsonView(JsonDataView.Internal.class)
    private LocalDateTime lastInventoryUpdate = LocalDateTime.now();

    @Transient
    private String categoryStr = "";

    @Nonnull
    @ElementCollection
    @CollectionTable(name = "product_stock_log")
    @OrderBy("logDate DESC")
    private List<StockLogEntry> stockLog = new ArrayList<>();

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return this.sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProductPrice getPrice() {
        return this.price;
    }

    public void setPrice(ProductPrice price) {
        this.price = price;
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

    public String getCategoryStr() {
        return this.getProductCategoriesStr();
    }

    public void setCategoryStr(String categoryStr) {
        this.categoryStr = categoryStr;
    }

    public Double getAvailableStock() {
        return Objects.isNull(this.availableStock) ? 0d : this.availableStock;
    }

    public void setAvailableStock(Double availableStock) {
        this.availableStock = availableStock;
    }

    public Double getCommitedStock() {
        return this.commitedStock;
    }

    public void setCommitedStock(Double commitedStock) {
        this.commitedStock = commitedStock;
    }

    public Set<RestConnectionExternalData> getRestConnectionData() {
        return this.restConnectionData;
    }

    public void setRestConnectionData(Set<RestConnectionExternalData> restConnectionData) {
        this.restConnectionData = restConnectionData;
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

    public List<StockLogEntry> getStockLog() {
        return this.stockLog;
    }

    public void setStockLog(List<StockLogEntry> stockLog) {
        this.stockLog = stockLog;
    }
}
