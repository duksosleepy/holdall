package com.xor.holdall.data.repository.promotions;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.promotions.PromotionalCoupon;

import java.util.List;

public interface PromotionalCouponRepository extends GWPagingSortingAndSearchRepo<PromotionalCoupon, Long> {
    public List<PromotionalCoupon> findAllByProducts_idAndApprovalStatusIn(long productId, List<ApprovalStatus> approvalStatuses);

    public PromotionalCoupon findByCouponCodeIgnoreCaseAndApprovalStatusIn(String couponCode, List<ApprovalStatus> approvalStatuses);

    List<PromotionalCoupon> findAllByIdNotInOrderByCreationDateDesc(List<Long> ids);
}
