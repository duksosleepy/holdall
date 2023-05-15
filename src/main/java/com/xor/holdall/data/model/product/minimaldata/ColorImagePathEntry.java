package com.xor.holdall.data.model.product.minimaldata;

import dev.hilla.Nonnull;

public class ColorImagePathEntry {

    @Nonnull
    private String itemColor;

    @Nonnull
    private String featuredImagePath;

    public ColorImagePathEntry() {
    }

    public ColorImagePathEntry(@Nonnull String itemColor, @Nonnull String featuredImagePath) {
        this.itemColor = itemColor;
        this.featuredImagePath = featuredImagePath;
    }

    public String getItemColor() {
        return itemColor;
    }

    public void setItemColor(String itemColor) {
        this.itemColor = itemColor;
    }

    public String getFeaturedImagePath() {
        return featuredImagePath;
    }

    public void setFeaturedImagePath(String featuredImagePath) {
        this.featuredImagePath = featuredImagePath;
    }
}