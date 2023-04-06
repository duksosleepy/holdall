package com.xor.holdall.endpoint.product.reviews;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.approval.ApprovalLevel;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.reviews.ProductReview;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.product.reviews.ProductReviewsRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.PermitAll;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Endpoint
@AnonymousAllowed
public class ProductReviewsEndpoint {

    @Autowired
    private ProductReviewsRepository reviewsRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private AppUserService userService;

    @Nonnull
    public List<@Nonnull ProductReview> getAllReviews(@Nonnull Product product) {
        return reviewsRepository.findAllByForProductAndApprovalStatusIn(product,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    @PermitAll
    @Nonnull
    public OperationResult<@Nonnull Boolean> submitReview(@Nonnull Double rating, @Nonnull String review,
            @Nonnull Long productId) {

        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (!(currentAppUser instanceof Customer)) {
            return OperationResult.error("You are not authorized to perform this operation");
        }

        Product product = productService.findById(productId).orElse(null);
        if (Objects.isNull(product)) {
            return OperationResult.error("Invalid product!");
        }

        if (rating <= 0 || StringUtils.isBlank(review)) {
            return OperationResult.error("Please enter your review and select atleast one star rating");
        }

        ProductReview productReview = new ProductReview();
        productReview.setRating(rating);
        productReview.setReview(review);
        productReview.setFromCustomer(((Customer) currentAppUser));
        productReview.setForProduct(product);
        productReview.setApprovalStatus(ApprovalStatus.PENDING_FOR_APPROVAL);

        List<AppUser> admins = userService.getByRoles(
                Arrays.asList(SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR));

        admins.forEach(user -> {
            ApprovalData approvalData = new ApprovalData();
            approvalData.setApprovalStatus(ApprovalStatus.PENDING_FOR_APPROVAL);
            approvalData.setLevel(ApprovalLevel.ALPHA_LEVEL);
            approvalData.setApproverUserId(user.getId());
            approvalData.setFromUserId(currentAppUser.getId());
            approvalData.setDescription("Submitted by customer");
            approvalData.setDataToApprove(productReview);
            productReview.getApprovals().add(approvalData);
        });

        ProductReview save = reviewsRepository.save(productReview);
        return OperationResult.ok(save != null);
    }
}
