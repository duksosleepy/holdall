package com.xor.holdall.data.repository.salesinvoice;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;

public interface SalesInvoiceRepository extends GWPagingSortingAndSearchRepo<SalesInvoice, Long> {
    public long countAllByWarehouseId(long warehouseId);
}
