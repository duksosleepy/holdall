package com.xor.holdall.data.repository.salesinvoice;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesinvoice.SalesInvoiceVoucher;

import java.util.List;

public interface SalesInvoiceVoucherRepository extends GWPagingSortingAndSearchRepo<SalesInvoiceVoucher, Long> {
    List<SalesInvoiceVoucher> findAllByForWarehouses_id(long warehouseId);
}
