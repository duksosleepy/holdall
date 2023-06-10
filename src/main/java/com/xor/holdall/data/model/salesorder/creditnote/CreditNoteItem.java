package com.xor.holdall.data.model.salesorder.creditnote;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.ProductVariation;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturnItem;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class CreditNoteItem extends AbstractEntity {

    @Nullable
    @ManyToOne
    @JoinColumn(name = "product_group_id")
    private ProductGroup product;

    @Nullable
    @ManyToOne
    @JoinColumn(name = "product_variation_id")
    private ProductVariation variation;

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "credited_product_id")
    private Product creditedItem;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    private Double price;

    private Double discount;

    private Double tax;

    @Nullable
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;

    @Nullable
    @OneToOne
    @JoinColumn(name = "so_invoice_item_id")
    private SalesInvoiceItem soInvoiceItem;

    @Nullable
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_return_item_id", nullable = true)
    private SalesExchangeReturnItem soReturnItem;

    public CreditNoteItem() {
    }

    public CreditNoteItem(SalesExchangeReturnItem item) {
        this.product = item.getProduct();
        this.variation = item.getVariation();
        this.quantity = item.getQuantity();
        this.price = item.getSoItem().getPrice();
        this.discount = item.getSoItem().getDiscount();
        this.tax = item.getSoItem().getTax();
        this.soItem = item.getSoItem();
        this.soReturnItem = item;
    }

    public ProductGroup getProduct() {
        return this.product;
    }

    public void setProduct(ProductGroup product) {
        this.product = product;
    }

    public ProductVariation getVariation() {
        return this.variation;
    }

    public void setVariation(ProductVariation variation) {
        this.variation = variation;
    }

    public Product getCreditedItem() {
        return creditedItem;
    }

    public void setCreditedItem(Product creditedItem) {
        this.creditedItem = creditedItem;
    }

    public Double getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public Double getPrice() {
        return this.price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getDiscount() {
        return this.discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getTax() {
        return this.tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public SalesOrderItem getSoItem() {
        return this.soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    @Nullable
    public SalesInvoiceItem getSoInvoiceItem() {
        return soInvoiceItem;
    }

    public void setSoInvoiceItem(@Nullable SalesInvoiceItem soInvoiceItem) {
        this.soInvoiceItem = soInvoiceItem;
    }

    public SalesExchangeReturnItem getSoReturnItem() {
        return this.soReturnItem;
    }

    public void setSoReturnItem(SalesExchangeReturnItem soReturnItem) {
        this.soReturnItem = soReturnItem;
    }
}
