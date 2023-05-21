package com.xor.holdall.data.model.salesrefund;

import com.xor.groundwork.domain.model.entities.AbstractEntity;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesreturn.SalesReturnReason;
import dev.hilla.Nonnull;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

@Entity
public class SalesOrderRefundItem extends AbstractEntity {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product;

    @NotNull
    @Nonnull
    @Column(nullable = false)
    private Double quantity = 0d;

    @NotNull
    @Nonnull
    @OneToOne
    @JoinColumn(name = "so_item_id")
    private SalesOrderItem soItem;

    @NotNull
    @OneToOne
    @JoinColumn(name = "sales_refund_refund_reason_id")
    private SalesRefundReason refundReason;

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Double getQuantity() {
        return quantity;
    }

    public void setQuantity(Double quantity) {
        this.quantity = quantity;
    }

    public SalesOrderItem getSoItem() {
        return soItem;
    }

    public void setSoItem(SalesOrderItem soItem) {
        this.soItem = soItem;
    }

    public SalesRefundReason getRefundReason() {
        return refundReason;
    }

    public void setRefundReason(SalesRefundReason refundReason) {
        this.refundReason = refundReason;
    }
}