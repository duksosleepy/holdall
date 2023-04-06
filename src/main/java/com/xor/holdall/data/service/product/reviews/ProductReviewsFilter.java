package com.xor.holdall.data.service.product.reviews;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.util.List;

public class ProductReviewsFilter {
    @Nullable
    private List<@Nonnull ApprovalStatus> approvalStatus;

    public List<ApprovalStatus> getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(List<ApprovalStatus> approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
}
