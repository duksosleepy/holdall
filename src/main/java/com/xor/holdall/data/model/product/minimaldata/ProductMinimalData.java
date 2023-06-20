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

    public ProductMinimalData(Product fromProduct, long warehouseId, InventoryTransactionRepository transactionRepository) {
        fromProduct = EComAppUtils.setAvailableInventoryToProduct(fromProduct, warehouseId, transactionRepository);
        if (Objects.isNull(fromProduct)) {
            return;
        }

        this.id = fromProduct.getId();
        this.featuredImage = fromProduct.getFeaturedImage();
        this.name = fromProduct.getName();
        this.sku = fromProduct.getSku();
        this.price = fromProduct.getPrice().getPrice();
        this.availableInventory = fromProduct.getAvailableStock();
    }
}
