package com.xor.holdall.endpoint.product.reviews;

import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.product.reviews.ProductReview;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.service.product.reviews.ProductReviewsFilter;
import com.xor.holdall.data.service.product.reviews.ProductReviewsService;
import com.xor.holdall.endpoint.AbstractEntityFilterableCrudEndpoint;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.RolesAllowed;
import java.util.List;
import java.util.Objects;

@Endpoint
@RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
        SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER })
public class AdminProductReviewsEndpoint
        extends AbstractEntityFilterableCrudEndpoint<ProductReview, ProductReviewsFilter> {

    private final ProductReviewsService reviewsService;

    @Autowired
    public AdminProductReviewsEndpoint(ProductReviewsService reviewsService) {
        this.reviewsService = reviewsService;
    }

    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    @Nonnull
    public OperationResult<@Nonnull ProductReview> approveReview(@Nonnull ProductReview review) {
        AppUser currentUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentUser)) {
            return OperationResult.error("You are not authorized to perform this action");
        }

        List<ApprovalData> approvals = review.getApprovals();
        boolean foundApproval = false;
        for (ApprovalData approvalData : approvals) {
            if (approvalData.getApproverUserId() == currentUser.getId()) {
                approvalData.setApprovalStatus(ApprovalStatus.APPROVED);
                foundApproval = true;
                break;
            }
        }

        if (foundApproval) {
            review.setApprovalStatus(ApprovalStatus.APPROVED);
            ProductReview save = reviewsService.save(review);
            if (Objects.nonNull(save)) {
                return OperationResult.ok(save);
            } else {
                return OperationResult.error("Unknown error occured, please try again");
            }
        } else {
            return OperationResult.error("You are not authorized to perform this action");
        }
    }

    @RolesAllowed({ SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR })
    @Nonnull
    public OperationResult<@Nonnull ProductReview> rejectReview(@Nonnull ProductReview review) {
        AppUser currentUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentUser)) {
            return OperationResult.error("You are not authorized to perform this action");
        }

        List<ApprovalData> approvals = review.getApprovals();
        boolean foundApproval = false;
        for (ApprovalData approvalData : approvals) {
            if (approvalData.getApproverUserId() == currentUser.getId()) {
                approvalData.setApprovalStatus(ApprovalStatus.REJECTED);
                foundApproval = true;
                break;
            }
        }

        if (foundApproval) {
            review.setApprovalStatus(ApprovalStatus.REJECTED);
            ProductReview save = reviewsService.save(review);
            if (Objects.nonNull(save)) {
                return OperationResult.ok(save);
            } else {
                return OperationResult.error("Unknown error occured, please try again");
            }
        } else {
            return OperationResult.error("You are not authorized to perform this action");
        }
    }

    @Override
    protected ProductReviewsService getService() {
        return reviewsService;
    }
}
