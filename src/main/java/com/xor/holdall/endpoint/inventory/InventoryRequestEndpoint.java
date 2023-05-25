package com.xor.holdall.endpoint.inventory;

import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.inventory.inventoryrequest.InventoryRequest;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.inventory.InventoryRequestFilters;
import com.xor.holdall.data.service.inventory.InventoryRequestService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Pageable;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class InventoryRequestEndpoint extends AbstractEntityFilterableCrudEndpoint<InventoryRequest, InventoryRequestFilters> {
    private final InventoryRequestService service;

    private final InventoryTransactionRepository transactionRepository;

    private final WarehouseRepository warehouseRepository;

    public InventoryRequestEndpoint(InventoryRequestService service,
                                    InventoryTransactionRepository transactionRepository,
                                    WarehouseRepository warehouseRepository) {
        this.service = service;
        this.transactionRepository = transactionRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    protected FilterableCrudService<InventoryRequest, InventoryRequestFilters> getService() {
        return service;
    }

    @Override
    @RolesAllowed(SystemUserDefaultRoles.STR_ROLE_ADMIN)
    public void delete(@Nonnull Long id) {
        super.delete(id);
    }

    @Nonnull
    public OperationResult<Boolean> deleteRequest(@Nonnull Long id) {
        var request = service.findById(id).orElse(null);
        if (Objects.isNull(request)) {
            return OperationResult.error("Unable to find this request at server, please try after some time!");
        }

        if (Objects.isNull(request.getCreatedBy()) || Objects.isNull(SecurityUtils.getCurrentAppUser())) {
            return OperationResult.error("You are not authorized to delete this inventory request");
        }

        if (!Objects.equals(request.getCreatedBy().getId(), SecurityUtils.getCurrentAppUser().getId())) {
            return OperationResult.error("You are not authorized to delete this inventory request");
        }

        if (!Objects.equals(request.getApprovalStatus(), ApprovalStatus.PENDING_FOR_APPROVAL)) {
            return OperationResult.error("Request is already been approved or processed, you can not delete this request now");
        }

        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        service.getRepository().deleteById(id);
        service.getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);

        return OperationResult.ok(Boolean.TRUE);
    }

    @Override
    public @Nonnull List<@Nonnull InventoryRequest> listPageable(@Nonnull InventoryRequestFilters inventoryRequestFilters, Pageable pageable) {
        List<@Nonnull InventoryRequest> inventoryRequests = super.listPageable(inventoryRequestFilters, pageable);
        for (InventoryRequest inventoryRequest : inventoryRequests) {
            inventoryRequest.setFulfillmentStatus(EComAppUtils.getFulfillmentStatusForInventoryRequest(inventoryRequest, inventoryRequest.getToWarehouse().getId(), transactionRepository));
        }

        return inventoryRequests;
    }

    @Override
    public @Nonnull List<@Nonnull InventoryRequest> list(InventoryRequestFilters inventoryRequestFilters) {
        List<@Nonnull InventoryRequest> inventoryRequests = super.list(inventoryRequestFilters);
        for (InventoryRequest inventoryRequest : inventoryRequests) {
            inventoryRequest.setFulfillmentStatus(EComAppUtils.getFulfillmentStatusForInventoryRequest(inventoryRequest, inventoryRequest.getToWarehouse().getId(), transactionRepository));
        }

        return inventoryRequests;
    }

    @Nonnull
    public OperationResult<Boolean> approveRequest(long requestId) {
        if (Objects.isNull(SecurityUtils.getCurrentAppUser())) {
            return OperationResult.error("You are not authorized to approve this request");
        }
        var request = service.findById(requestId).orElse(null);
        if (Objects.isNull(request)) {
            return OperationResult.error("Unable to find this request at server, please try after some time!");
        }

        if (CollectionUtils.isEmpty(request.getApprovals())) {
            return OperationResult.error("You are not authorized to approve this request");
        }

        boolean foundApproval = false;
        for (ApprovalData approval : request.getApprovals()) {
            if (Objects.equals(approval.getApproverUserId(), SecurityUtils.getCurrentAppUser().getId())) {
                foundApproval = true;
                approval.setApprovalStatus(ApprovalStatus.APPROVED);
                request.setApprovalStatus(ApprovalStatus.APPROVED);
            }
        }

        if (foundApproval) {
            service.save(request);
            return OperationResult.ok(Boolean.TRUE);
        }

        return OperationResult.error("You are not authorized to approve this request");
    }

    @Nonnull
    public OperationResult<Boolean> rejectRequest(long requestId, String rejectionReason) {
        if (Objects.isNull(SecurityUtils.getCurrentAppUser())) {
            return OperationResult.error("You are not authorized to reject this request");
        }

        var request = service.findById(requestId).orElse(null);
        if (Objects.isNull(request)) {
            return OperationResult.error("Unable to find this request at server, please try after some time!");
        }

        if (Objects.equals(request.getApprovalStatus(), ApprovalStatus.REJECTED)) {
            return OperationResult.error("Request is already rejected");
        }

        if (CollectionUtils.isEmpty(request.getApprovals())) {
            return OperationResult.error("You are not authorized to reject this request");
        }

        boolean foundApproval = false;
        for (ApprovalData approval : request.getApprovals()) {
            if (Objects.equals(approval.getApproverUserId(), SecurityUtils.getCurrentAppUser().getId())) {
                foundApproval = true;
                approval.setApprovalStatus(ApprovalStatus.REJECTED);
                approval.setRejectionReason(rejectionReason);
                request.setApprovalStatus(ApprovalStatus.REJECTED);
                request.setRejectionReason(rejectionReason);
            }
        }

        if (foundApproval) {
            service.save(request);
            return OperationResult.ok(Boolean.TRUE);
        }

        return OperationResult.error("You are not authorized to reject this request");
    }
}
