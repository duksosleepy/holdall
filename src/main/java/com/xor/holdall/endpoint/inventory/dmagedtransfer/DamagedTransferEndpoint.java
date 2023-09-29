package com.xor.holdall.endpoint.inventory.dmagedtransfer;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.inventory.InventoryTransaction;
import com.xor.holdall.data.model.inventory.InventoryTransactionType;
import com.xor.holdall.data.model.inventory.damagedtransfer.DamagedTransferItem;
import com.xor.holdall.data.model.inventory.damagedtransfer.DamagedTransferRequest;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.warehouse.Warehouse;
import com.xor.holdall.data.repository.inventory.InventoryTransactionRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.inventory.InventoryRequestFilters;
import com.xor.holdall.data.service.inventory.damagedtransfer.DamagedTransferRequestService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.security.RolesAllowed;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
public class DamagedTransferEndpoint extends AbstractEntityFilterableCrudEndpoint<DamagedTransferRequest, InventoryRequestFilters> {
    private final DamagedTransferRequestService service;

    private final InventoryTransactionRepository transactionRepository;

    private final WarehouseRepository warehouseRepository;

    private final ProductRepository productRepository;

    public DamagedTransferEndpoint(DamagedTransferRequestService service,
                                   InventoryTransactionRepository transactionRepository,
                                   WarehouseRepository warehouseRepository, ProductRepository productRepository) {
        this.service = service;
        this.transactionRepository = transactionRepository;
        this.warehouseRepository = warehouseRepository;
        this.productRepository = productRepository;
    }

    @Override
    protected FilterableCrudService<DamagedTransferRequest, InventoryRequestFilters> getService() {
        return service;
    }

    @Override
    @RolesAllowed(SystemUserDefaultRoles.STR_ROLE_ADMIN)
    public void delete(@Nonnull Long id) {
        super.delete(id);
    }

    @Nonnull
    public OperationResult<Boolean> deleteTransferRequest(@Nonnull Long id) {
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
            var saved = service.save(request);

            for (DamagedTransferItem transferItem : saved.getDamagedTransferItems()) {
                InventoryTransaction outwardTransaction = new InventoryTransaction();
                outwardTransaction.setProduct(transferItem.getProduct());
                outwardTransaction.setTransactionType(InventoryTransactionType.INVENTORY_OUTWARD_DAMAGED);
                outwardTransaction.setQuantity(transferItem.getQuantity());
                outwardTransaction.setReferenceId(saved.getId());
                outwardTransaction.setWarehouse(saved.getFromWarehouse());
                outwardTransaction.setCreationDate(LocalDateTime.now());
                outwardTransaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                transactionRepository.save(outwardTransaction);

                InventoryTransaction inwardTransaction = new InventoryTransaction();
                inwardTransaction.setProduct(transferItem.getProduct());
                inwardTransaction.setTransactionType(InventoryTransactionType.INVENTORY_INWARD_DAMAGED);
                inwardTransaction.setQuantity(transferItem.getQuantity());
                inwardTransaction.setReferenceId(saved.getId());
                inwardTransaction.setWarehouse(saved.getToWarehouse());
                inwardTransaction.setCreationDate(LocalDateTime.now());
                inwardTransaction.setCreatedBy(GWSecurityUtils.getCurrentAppUserOrSystemDaemon());
                transactionRepository.save(inwardTransaction);
            }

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

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public List<@Nonnull Product> getAllDamagedProducts() {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return Collections.emptyList();
        }

        LocalDateTime startDate = CommonUtils.getStartDateFilter().atStartOfDay();
        LocalDateTime endDate = CommonUtils.getEndOfTheDay();

        List<Product> allDamagedProducts = productRepository.findAllDamagedProducts("", List.of(warehouse),
                InventoryTransactionType.getAllDamagedTypes(),
                InventoryTransactionType.getAllDamagedOutwardDirect(), startDate, endDate);

        for (Product damagedProduct : allDamagedProducts) {
            double damagedStock = EComAppUtils.getTotalDamagedInventoryForProduct(damagedProduct.getId(), warehouse.getId(), transactionRepository, startDate, endDate);
            damagedProduct.setStockDamaged(damagedStock);
        }

        return allDamagedProducts;
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_STORE_MANAGER})
    public boolean canCreateTransferRequest() {
        Warehouse warehouse = EComAppUtils.getCurrentWarehouseUserWarehouse(warehouseRepository);
        if (Objects.isNull(warehouse)) {
            return false;
        }

        try {
            List<DamagedTransferRequest> fromWarehouse = service.getRepository().gwFindByFilter(
                    GWFilter.equalsAnd(warehouse, "fromWarehouse"),
                    GWFilter.equalsAnd(ApprovalStatus.PENDING_FOR_APPROVAL, "approvalStatus"));
            return fromWarehouse.size() == 0;
        } catch (UnsupportedFilterTypeException e) {
            return false;
        }
    }
}
