package com.xor.holdall.data.repository.warehouse;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.organization.Organization;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.warehouse.WarehouseUser;
import com.xor.holdall.data.model.warehouse.Warehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WarehouseUserRepository extends GWPagingSortingAndSearchRepo<WarehouseUser, Long> {

    @Query("select u from WarehouseUser u where u.id in (select apur.user.id from AppUserRole apur where apur.role in ?1) and u.approvalStatus in (?2)")
    public List<WarehouseUser> findAllByRoleIn(List<String> roles,
                                                           List<ApprovalStatus> status);

    @Query("select u from WarehouseUser u where u.id in (select apur.user.id from AppUserRole apur where apur.role in ?2) and u.warehouse.id = ?1 and u.approvalStatus in (?3)")
    public List<WarehouseUser> findAllByWarehouseAndRoleIn(long warehouseId, List<String> roles,
                                                     List<ApprovalStatus> status);
}