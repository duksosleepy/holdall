package com.xor.holdall.data.service.salesinvoice;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.salesinvoice.SalesInvoice;
import com.xor.holdall.data.repository.salesinvoice.SalesInvoiceRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalesInvoiceFiltersService extends AbstractEntityFilterableCrudService<SalesInvoice, SalesInvoiceFilters> {

    private final SalesInvoiceRepository _repo;

    private final WarehouseRepository warehouseRepository;

    protected SalesInvoiceFiltersService(SalesInvoiceRepository repo, WarehouseRepository warehouseRepository) {
        super(repo);
        _repo = repo;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    public List<SalesInvoice> findAnyMatchingByFilter(Optional<SalesInvoiceFilters> filter) {
        if (filter == null || !filter.isPresent()) {
            return CommonUtils.iterableToList(getRepository().findAll());
        }

        Pageable pageable = PageRequest.of(0, Integer.MAX_VALUE);

        SalesInvoiceFilters invoiceFilters = filter.get();
        if (CollectionUtils.isEmpty(invoiceFilters.getWarehouses())) {
            invoiceFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }

        String noFilter = invoiceFilters.getFilter();
        if (StringUtils.isNotBlank(noFilter)) {
            return _repo.getAllInvoicesForNoAndDate(noFilter, invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses(), pageable).getContent();
        }

        return _repo.getAllInvoicesForDate(invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses(), pageable).getContent();
    }

    @Override
    public Page<SalesInvoice> findAnyMatching(Optional<SalesInvoiceFilters> filter, Pageable pageable) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().findAll(pageable);
        }

        SalesInvoiceFilters invoiceFilters = filter.get();
        if (CollectionUtils.isEmpty(invoiceFilters.getWarehouses())) {
            invoiceFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }

        String noFilter = invoiceFilters.getFilter();
        if (StringUtils.isNotBlank(noFilter)) {
            return _repo.getAllInvoicesForNoAndDate(noFilter, invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses(), pageable);
        }

        return _repo.getAllInvoicesForDate(invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses(), pageable);
    }

    @Override
    public long countAnyMatchingByFilter(Optional<SalesInvoiceFilters> filter) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().count();
        }

        SalesInvoiceFilters invoiceFilters = filter.get();

        if (CollectionUtils.isEmpty(invoiceFilters.getWarehouses())) {
            invoiceFilters.setWarehouses(EComAppUtils.getCurrentUserWarehouses(warehouseRepository));
        }

        String noFilter = invoiceFilters.getFilter();
        if (StringUtils.isNotBlank(noFilter)) {
            return _repo.countAllInvoicesForNoAndDate(noFilter, invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses());
        }

        return _repo.countAllInvoicesForDate(invoiceFilters.getStartDateFilterSafe(), invoiceFilters.getEndDateFilterSafe(), ApprovalStatus.getActiveCompatibleStatus(), invoiceFilters.getWarehouses());
    }
}
