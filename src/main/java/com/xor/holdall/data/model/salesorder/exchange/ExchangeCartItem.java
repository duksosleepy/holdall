package com.xor.holdall.data.model.salesorder.exchange;

import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import dev.hilla.Nonnull;

import java.io.Serializable;

/**
 * Intended only for frontend usage
 */
public class ExchangeCartItem implements Serializable {

    @Nonnull
    private SalesOrderItem soItem;

    @Nonnull
    private CartItem exhnageItem;

    private boolean selectedForExchange;

    @Nonnull
    private Double quantity;

    public SalesOrderItem getSoItem() {
        return this.soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    public CartItem getExhnageItem() {
        return this.exhnageItem;
    }

    public void setExhnageItem(CartItem exhnageItem) {
        this.exhnageItem = exhnageItem;
    }

    public boolean isSelectedForExchange() {
        return this.selectedForExchange;
    }

    public boolean getSelectedForExchange() {
        return this.selectedForExchange;
    }

    public void setSelectedForExchange(boolean selectedForExchange) {
        this.selectedForExchange = selectedForExchange;
    }

    public Double getQuantity() {
        return this.quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }
}
