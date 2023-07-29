package com.xor.holdall.data.repository.salesinvoice;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface SalesInvoiceRepository extends GWPagingSortingAndSearchRepo<SalesInvoice, Long> {
    @Query("select count(salesInvoice) from SalesInvoice salesInvoice where salesInvoice.invoiceDate between ?1 and ?2 and salesInvoice.approvalStatus in (?3) and salesInvoice.warehouse in (?4)")
    public int countTotalInvoicesForDate(LocalDate startDate, LocalDate endDate, List<ApprovalStatus> statuses, List<Warehouse> warehouses);

    public long countAllByWarehouseId(long warehouseId);

    // ******************** Report Related *********************** //
    @Query("select salesInvoice from SalesInvoice salesInvoice where salesInvoice.invoiceNo like '%?1%' and salesInvoice.approvalStatus in (?2) and salesInvoice.warehouse in (?3)")
    public Page<SalesInvoice> getAllInvoicesForNo(String noFilter, List<ApprovalStatus> statuses, List<Warehouse> warehouses, Pageable pageable);

    @Query("select salesInvoice from SalesInvoice salesInvoice where salesInvoice.invoiceNo like '%?1%' and salesInvoice.invoiceDate between ?2 and ?3 and salesInvoice.approvalStatus in (?4) and salesInvoice.warehouse in (?5)")
    public Page<SalesInvoice> getAllInvoicesForNoAndDate(String noFilter, LocalDate startDate, LocalDate endDate, List<ApprovalStatus> statuses, List<Warehouse> warehouses, Pageable pageable);

    @Query("select salesInvoice from SalesInvoice salesInvoice where salesInvoice.invoiceDate between ?1 and ?2 and salesInvoice.approvalStatus in (?3) and salesInvoice.warehouse in (?4)")
    public Page<SalesInvoice> getAllInvoicesForDate(LocalDate startDate, LocalDate endDate, List<ApprovalStatus> statuses, List<Warehouse> warehouses, Pageable pageable);

    @Query("select count(salesInvoice) from SalesInvoice salesInvoice where salesInvoice.invoiceDate between ?1 and ?2 and salesInvoice.approvalStatus in (?3) and salesInvoice.warehouse in (?4)")
    public int countAllInvoicesForDate(LocalDate startDate, LocalDate endDate, List<ApprovalStatus> statuses, List<Warehouse> warehouses);

    @Query("select count(salesInvoice) from SalesInvoice salesInvoice where salesInvoice.invoiceNo like '%?1%' and salesInvoice.approvalStatus in (?2) and salesInvoice.warehouse in (?3)")
    public int countAllInvoicesForNo(String noFilter, List<ApprovalStatus> statuses, List<Warehouse> warehouses);

    @Query("select count(salesInvoice) from SalesInvoice salesInvoice where salesInvoice.invoiceNo like '%?1%' and salesInvoice.invoiceDate between ?2 and ?3 and salesInvoice.approvalStatus in (?4) and salesInvoice.warehouse in (?5)")
    public int countAllInvoicesForNoAndDate(String noFilter, LocalDate startDate, LocalDate endDate, List<ApprovalStatus> statuses, List<Warehouse> warehouses);


}
