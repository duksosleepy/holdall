package com.xor.holdall.data.model.inventory;

import java.util.Arrays;
import java.util.List;

public enum InventoryTransactionType {
    INVENTORY_INWARD_OPENING,
    INVENTORY_INWARD_GRN,
    INVENTORY_COMMITTED,
    INVENTORY_COMMITTED_REFUND,
    INVENTORY_RETURN_PAYMENT_FAILED,
    INVENTORY_RETURN_CANCELLED,
    INVENTORY_RETURN_REFUND,
    INVENTORY_INWARD_RETURN,
    INVENTORY_INWARD_RETURN_DAMAGED,
    INVENTORY_OUTWARD_SHIPPED;


    public static List<InventoryTransactionType> getAllInwardTypes() {
        return Arrays.asList(INVENTORY_INWARD_OPENING, INVENTORY_INWARD_GRN, INVENTORY_COMMITTED_REFUND,
                INVENTORY_RETURN_PAYMENT_FAILED, INVENTORY_RETURN_CANCELLED,
                INVENTORY_RETURN_REFUND, INVENTORY_INWARD_RETURN);
    }

    public static List<InventoryTransactionType> getAllOutwardTypes() {
        return Arrays.asList(INVENTORY_OUTWARD_SHIPPED);
    }

    public static List<InventoryTransactionType> getAllCommittedTypes() {
        return Arrays.asList(INVENTORY_COMMITTED);
    }
}
