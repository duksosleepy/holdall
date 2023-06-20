package com.xor.holdall.data.repository.salesinvoice;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface SalesInvoiceRepository extends GWPagingSortingAndSearchRepo<SalesInvoice, Long> {

    @Query("select count(salesInvoice.id) from SalesInvoice salesInvoice where salesInvoice.invoiceDate between ?1 and ?2 and salesInvoice.warehouse in (?3)")
    public int getTotalInvoicesForDate(LocalDate startDate, LocalDate endDate, List<Warehouse> warehouses);

    public long countAllByWarehouseId(long warehouseId);
}
