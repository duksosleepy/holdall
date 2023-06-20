package com.xor.holdall.data.model.salesinvoice.exchange;

import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceItem;

public class SalesInvoiceExchangeItem {
    private Product product;

    private Product exchangeProduct;

    private Double quantityExchanged = 0d;

    private SalesInvoiceItem salesInvoiceItem;

    private Double tax;

    private double discount;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Product getExchangeProduct() {
        return exchangeProduct;
    }

    public void setExchangeProduct(Product exchangeProduct) {
        this.exchangeProduct = exchangeProduct;
    }

    public Double getQuantityExchanged() {
        return quantityExchanged;
    }

    public void setQuantityExchanged(Double quantityExchanged) {
        this.quantityExchanged = quantityExchanged;
    }

    public SalesInvoiceItem getSalesInvoiceItem() {
        return salesInvoiceItem;
    }

    public void setSalesInvoiceItem(SalesInvoiceItem salesInvoiceItem) {
        this.salesInvoiceItem = salesInvoiceItem;
    }

    public Double getTax() {
        return tax;
    }

    public void setTax(Double tax) {
        this.tax = tax;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }
}
