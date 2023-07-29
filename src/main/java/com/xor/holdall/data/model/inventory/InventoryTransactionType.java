package com.xor.holdall.data.model.inventory;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;

import java.util.List;

public enum InventoryTransactionType {

    /* Opening / Inward */
    INVENTORY_INWARD_OPENING("Opening"),
    INVENTORY_INWARD_GRN("In GRN"),
    /* Opening */

    // Sales Order
    // Sold
    INVENTORY_COMMITTED("Committed"),
    INVENTORY_OUTWARD_SHIPPED("Shipped"),

    // Return
    INVENTORY_COMMITTED_REFUND("Order Refund"),
    INVENTORY_COMMITTED_REFUND_MISSING("Order Missing"),
    INVENTORY_COMMITTED_REFUND_DAMAGED("Refund Damaged"),
    INVENTORY_RETURN_PAYMENT_FAILED("Return Payment Failed"),
    INVENTORY_RETURN_CANCELLED("Return Cancelled"),
    INVENTORY_INWARD_RETURN("Returned"),
    INVENTORY_INWARD_RETURN_DAMAGED("Returned Damaged"),
    //Sales Order End

    // Sales Invoice
    //Sold
    INVENTORY_OUTWARD_INVOICED("Invoice Outward"),

    //Return
    INVENTORY_RETURN_INVOICE_CANCELLED("Return Cancelled"),
    INVENTORY_INVOICE_RETURN_REFUND("Return Refunded"),
    INVENTORY_INWARD_INVOICE_RETURN_DAMAGED("Returned Damaged"),
    INVENTORY_RETURN_EXCHANGE("Exchange Return"),

    // Sales Invoice End

    //Transfer Return
    INVENTORY_INWARD_TRANSFER("Inward Transfer"),
    INVENTORY_INWARD_TRANSFER_DAMAGED("Transfer Inward Damaged"),
    INVENTORY_INWARD_TRANSFER_MISSING("Transfer Inward Missing"),
    INVENTORY_OUTWARD_TRANSFER("Transfer Outward"),

    // Damaged Outward
    INVENTORY_OUTWARD_DAMAGED("Outward Damaged"), /* Direct outward from @DamagedTransferRequest approval */
    INVENTORY_INWARD_DAMAGED("Inward Damaged");  /* Direct inward from @DamagedTransferRequest approval */

    private final String formatted;
    InventoryTransactionType(String formatted) {
        this.formatted = formatted;
    }

    public String getFormatted() {
        return formatted;
    }

    // Methods For Damaged Transfer
    public static List<InventoryTransactionType> getAllDamagedInwardDirect() {
        return List.of(INVENTORY_INWARD_DAMAGED);
    }

    public static List<InventoryTransactionType> getAllDamagedOutwardDirect() {
        return List.of(INVENTORY_OUTWARD_DAMAGED);
    }


    // Methods For Inventory Report
    public static List<InventoryTransactionType> getAllOpeningGRNInwardTypes() {
        return List.of(INVENTORY_INWARD_OPENING, INVENTORY_INWARD_GRN);
    }

    public static List<InventoryTransactionType> getAllNonDamagedInwardTypes() {
        return Lists.newArrayList(Iterables.concat(getAllOpeningGRNInwardTypes(), getAllTransferInwardTypes(),
                getAllOrderReturnTypes(), getAllInvoiceReturnTypes()));
    }

    public static List<InventoryTransactionType> getAllOutwardTypes() {
        return Lists.newArrayList(Iterables.concat(getAllSoldTypes(), getAllTransferOutwardTypes()));
    }

    public static List<InventoryTransactionType> getAllCommittedTypes() {
        return List.of(INVENTORY_COMMITTED);
    }

    public static List<InventoryTransactionType> getAllCommittedReturnTypes() {
        return List.of(INVENTORY_COMMITTED_REFUND_MISSING, INVENTORY_COMMITTED_REFUND_DAMAGED);
    }


    public static List<InventoryTransactionType> getAllDamagedTypes() {
        return Lists.newArrayList(Iterables.concat(getAllTransferDamagedTypes(), getAllOrderDamagedReturnTypes(),
                getAllInvoiceDamagedReturnTypes(), getAllDamagedInwardDirect()));
    }

    public static List<InventoryTransactionType> getAllMissingTypes() {
        return Lists.newArrayList(Iterables.concat(getAllTransferMissingTypes(), getAllOrderMissingReturnTypes()));
    }


    //Methods for transfer calculation
    public static List<InventoryTransactionType> getAllTransferInwardTypes() {
        return List.of(INVENTORY_INWARD_TRANSFER);
    }

    public static List<InventoryTransactionType> getAllTransferDamagedTypes() {
        return List.of(INVENTORY_INWARD_TRANSFER_DAMAGED);
    }

    public static List<InventoryTransactionType> getAllTransferMissingTypes() {
        return List.of(INVENTORY_INWARD_TRANSFER_MISSING);
    }

    public static List<InventoryTransactionType> getAllTransferOutwardTypes() {
        return List.of(INVENTORY_OUTWARD_TRANSFER);
    }

    // Methods for Sold calculation
    public static List<InventoryTransactionType> getAllNonSoldTypes() {
        return Lists.newArrayList(Iterables.concat(getAllOrderNonSoldTypes(), getAllInvoiceNonSoldTypes()));
    }

    public static List<InventoryTransactionType> getAllSoldTypes() {
        return Lists.newArrayList(Iterables.concat(getAllOrderSoldTypes(), getAllInvoiceSoldTypes()));
    }

    public static List<InventoryTransactionType> getAllOrderInvoiceReturnTypes() {
        return Lists.newArrayList(Iterables.concat(getAllOrderReturnTypes(), getAllInvoiceReturnTypes()));
    }

    // Methods for Sold calculation Order
    public static List<InventoryTransactionType> getAllOrderSoldTypes() {
        return List.of(INVENTORY_COMMITTED, INVENTORY_OUTWARD_SHIPPED);
    }

    public static List<InventoryTransactionType> getAllOrderNonSoldTypes() {
        return Lists.newArrayList(Iterables.concat(getAllOrderReturnTypes(), getAllOrderDamagedReturnTypes(), getAllOrderMissingReturnTypes()));
    }

    public static List<InventoryTransactionType> getAllOrderReturnTypes() {
        return List.of(INVENTORY_COMMITTED_REFUND, INVENTORY_RETURN_PAYMENT_FAILED, INVENTORY_RETURN_CANCELLED, INVENTORY_INWARD_RETURN);
    }

    public static List<InventoryTransactionType> getAllOrderDamagedReturnTypes() {
        return List.of(INVENTORY_COMMITTED_REFUND_DAMAGED, INVENTORY_INWARD_RETURN_DAMAGED);
    }

    public static List<InventoryTransactionType> getAllOrderMissingReturnTypes() {
        return List.of(INVENTORY_COMMITTED_REFUND_MISSING);
    }

    // Methods for Sold calculation Invoice
    public static List<InventoryTransactionType> getAllInvoiceSoldTypes() {
        return List.of(INVENTORY_OUTWARD_INVOICED);
    }

    public static List<InventoryTransactionType> getAllInvoiceNonSoldTypes() {
        return Lists.newArrayList(Iterables.concat(getAllInvoiceReturnTypes(), getAllInvoiceDamagedReturnTypes()));
    }


    public static List<InventoryTransactionType> getAllInvoiceReturnTypes() {
        return List.of(INVENTORY_RETURN_INVOICE_CANCELLED, INVENTORY_INVOICE_RETURN_REFUND, INVENTORY_RETURN_EXCHANGE);
    }

    public static List<InventoryTransactionType> getAllInvoiceDamagedReturnTypes() {
        return List.of(INVENTORY_INWARD_INVOICE_RETURN_DAMAGED);
    }


}
