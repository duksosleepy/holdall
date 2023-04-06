package com.xor.holdall.exceptions;

public class OrderMarkedAsPaymentFailedBySystem extends RuntimeException {
    public OrderMarkedAsPaymentFailedBySystem() {
        super("Order Marked as payment failed by system");
    }
}
