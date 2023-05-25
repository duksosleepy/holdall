package com.xor.holdall.data.service.inventory;

import com.xor.groundwork.annotations.gwsearch.GWSearchBinding;
import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.approval.ApprovalLevel;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.repository.inventory.InventoryRequestRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class InventoryRequestService extends AbstractEntityFilterableCrudService<InventoryRequest, InventoryRequestFilters> {

    private final InventoryRequestRepository _repo;
    private final WarehouseRepository warehouseRepository;

    protected InventoryRequestService(InventoryRequestRepository repo,
                                      WarehouseRepository warehouseRepository) {
        super(repo);
        this._repo = repo;
        this.warehouseRepository = warehouseRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(InventoryRequest inventoryRequest) {
        inventoryRequest.setApprovalStatus(ApprovalStatus.PENDING_FOR_APPROVAL);

        if (StringUtils.isEmpty(inventoryRequest.getInventoryRequestNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            inventoryRequest.setInventoryRequestNo("INREQ-" + finYearData.getYearInStringFormat() + "-" + (getRepository().count() + 1));
        }

        if (Objects.isNull(inventoryRequest.getFromWarehouse())) {
            var currentWarehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
            if (Objects.nonNull(currentWarehouse)) {
                inventoryRequest.setFromWarehouse(currentWarehouse);
            }
        }

        if (CollectionUtils.isEmpty(inventoryRequest.getApprovals())) {
            ApprovalData approvalData = new ApprovalData();
            approvalData.setApproverUserId(inventoryRequest.getToManager().getId());
            approvalData.setDataToApprove(inventoryRequest);
            approvalData.setDescription("Waiting for approval");
            approvalData.setFromUserId(SecurityUtils.getCurrentAppUser().getId());
            approvalData.setLevel(ApprovalLevel.ALPHA_LEVEL);

            inventoryRequest.setApprovals(List.of(approvalData));
        }
    }

    private void afterSaveNew(InventoryRequest inventoryRequest) {
    }

    @Override
    public List<InventoryRequest> findAnyMatchingByFilter(Optional<InventoryRequestFilters> filter) {
        if (filter.isEmpty()) {
            return CommonUtils.iterableToList(_repo.findAll());
        }

        var page = Pageable.ofSize(Integer.MAX_VALUE);
        try {
            return _repo.gwFindByFilter(getApplicableFilters(filter.get()), page).getContent();
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    @Override
    public Page<InventoryRequest> findAnyMatchingByFilter(Optional<InventoryRequestFilters> filter, Pageable pageable) {
        if (filter.isEmpty()) {
            return _repo.findAll(pageable);
        }

        try {
            return _repo.gwFindByFilter(getApplicableFilters(filter.get()), pageable);
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return Page.empty();
        }
    }

    @Override
    public long countAnyMatchingByFilter(Optional<InventoryRequestFilters> filter) {
        if (filter.isEmpty()) {
            return _repo.count();
        }

        try {
            return _repo.gwCountByFilter(getApplicableFilters(filter.get()));
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public GWFilter[] getApplicableFilters(InventoryRequestFilters filters) {
        boolean haveNoFilter = StringUtils.isNotBlank(filters.getNoFilter());
        boolean haveFromWarehouse = Objects.nonNull(filters.getFromWarehouse());
        boolean haveToManagerFilter = Objects.nonNull(filters.getToWarehouseManger());

        if (CollectionUtils.isEmpty(filters.getStatus())) {
            filters.setStatus(ApprovalStatus.getNonDeleteStatus());
        }

        List<GWFilter> applicableFilters = new ArrayList<>();
        if (haveNoFilter) {
            var requestNoFilter = GWFilter.build(filters.getNoFilter(), GWSearchFilterType.LIKE, GWSearchBinding.AND, "inventoryRequestNo");
            applicableFilters.add(requestNoFilter);
        }

        if (haveFromWarehouse) {
            var fromWarehouseFilter = GWFilter.build(filters.getFromWarehouse(), GWSearchFilterType.EQUALS, GWSearchBinding.AND, "fromWarehouse");
            applicableFilters.add(fromWarehouseFilter);
        }

        if (haveToManagerFilter) {
            var toManagerFiler = GWFilter.build(filters.getToWarehouseManger(), GWSearchFilterType.EQUALS, GWSearchBinding.AND, "toManager");
            applicableFilters.add(toManagerFiler);
        }

        GWFilter statusFilter = GWFilter.build(filters.getStatus(), GWSearchFilterType.IN, GWSearchBinding.AND, "approvalStatus");
        applicableFilters.add(statusFilter);

        return applicableFilters.toArray(GWFilter[]::new);
    }

}
