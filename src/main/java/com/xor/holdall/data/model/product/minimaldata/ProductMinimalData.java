package com.xor.holdall.data.model.product.minimaldata;

import com.xor.holdall.data.model.media.AppMedia;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Nonnull;

import java.util.Objects;

public class ProductMinimalData {

    @Nonnull
    private Long id;

    @Nonnull
    private AppMedia featuredImage;

    @Nonnull
    private String name;

    @Nonnull
    private String sku;

    @Nonnull
    private Double availableInventory;

    @Nonnull
    private Double price;

    @Nonnull
    private Double totalSold;

    @Nonnull
    private Double totalSoldInvoice;

    @Nonnull
    private Double totalSoldOnlineOrder;

    @Nonnull
    private Double totalMissing;

    @Nonnull
    private Double totalDamaged;

    public ProductMinimalData(Product fromProduct, long warehouseId, InventoryTransactionRepository transactionRepository) {
        fromProduct = EComAppUtils.addInventoryToProduct(fromProduct, warehouseId, transactionRepository);
        if (Objects.isNull(fromProduct)) {
            return;
        }

        this.id = fromProduct.getId();
        this.featuredImage = fromProduct.getFeaturedImage();
        this.name = fromProduct.getName();
        this.sku = fromProduct.getSku();
        this.price = fromProduct.getPrice().getPrice();
        this.availableInventory = fromProduct.getAvailableStock();
        this.totalSold = fromProduct.getTotalSoldInvoice();
        this.totalSoldInvoice = fromProduct.getTotalSoldInvoice();
        this.totalSoldOnlineOrder = fromProduct.getTotalSoldOnlineOrder();
        this.totalMissing = fromProduct.getStockMissing();
        this.totalDamaged = fromProduct.getStockDamaged();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AppMedia getFeaturedImage() {
        return featuredImage;
    }

    public void setFeaturedImage(AppMedia featuredImage) {
        this.featuredImage = featuredImage;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Double getAvailableInventory() {
        return availableInventory;
    }

    public void setAvailableInventory(Double availableInventory) {
        this.availableInventory = availableInventory;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getTotalSold() {
        return totalSold;
    }

    public void setTotalSold(Double totalSold) {
        this.totalSold = totalSold;
    }

    public Double getTotalSoldInvoice() {
        return totalSoldInvoice;
    }

    public void setTotalSoldInvoice(Double totalSoldInvoice) {
        this.totalSoldInvoice = totalSoldInvoice;
    }

    public Double getTotalSoldOnlineOrder() {
        return totalSoldOnlineOrder;
    }

    public void setTotalSoldOnlineOrder(Double totalSoldOnlineOrder) {
        this.totalSoldOnlineOrder = totalSoldOnlineOrder;
    }

    public Double getTotalMissing() {
        return totalMissing;
    }

    public void setTotalMissing(Double totalMissing) {
        this.totalMissing = totalMissing;
    }

    public Double getTotalDamaged() {
        return totalDamaged;
    }

    public void setTotalDamaged(Double totalDamaged) {
        this.totalDamaged = totalDamaged;
    }
}
