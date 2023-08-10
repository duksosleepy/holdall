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
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.product.reviews.ProductReviewsRepository;
import com.xor.holdall.data.service.product.ProductService;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import javax.annotation.security.PermitAll;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Endpoint
@AnonymousAllowed
public class ProductReviewsEndpoint {

    private final ProductReviewsRepository reviewsRepository;

    private final ProductService productService;

    private final AppUserService userService;

    private final CustomerRepository customerRepository;

    public ProductReviewsEndpoint(ProductReviewsRepository reviewsRepository, ProductService productService,
                                  AppUserService userService, CustomerRepository customerRepository) {
        this.reviewsRepository = reviewsRepository;
        this.productService = productService;
        this.userService = userService;
        this.customerRepository = customerRepository;
    }

    @Nonnull
    public int getTotalNoReviews(@Nonnull Product product) {
        return reviewsRepository.countAllByForProductAndApprovalStatusIn(product,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    @Nonnull
    public List<@Nonnull ProductReview> getAllReviews(@Nonnull Product product) {
        return reviewsRepository.findAllByForProductAndApprovalStatusIn(product,
                ApprovalStatus.getActiveCompatibleStatus());
    }

    @Nonnull
    public List<@Nonnull ProductReview> getAllReviewsWithFilters(@Nonnull Product product, double ratingFilter, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.DESC, "creationDate");
        if (StringUtils.isNotBlank(sortBy)) {
            switch (sortBy) {
                case "Highest Rated":
                    sort = Sort.by(Sort.Direction.DESC, "rating");
                    break;
                case "Lowest Rated":
                    sort = Sort.by(Sort.Direction.ASC, "rating");
                    break;
            }
        }

        if (ratingFilter < 0) {
            return reviewsRepository.findAllByForProductAndApprovalStatusIn(product, ApprovalStatus.getActiveCompatibleStatus(),
                    PageRequest.of(0, Integer.MAX_VALUE, sort)).getContent();
        }

        return reviewsRepository.findAllByForProductAndRatingEqualsAndApprovalStatusIn(product, ratingFilter,
                ApprovalStatus.getActiveCompatibleStatus(), PageRequest.of(0, Integer.MAX_VALUE, sort)).getContent();
    }

    @PermitAll
    @Nonnull
    public OperationResult<@Nonnull Boolean> submitReview(@Nonnull Double rating, @Nonnull String review,
                                                          @Nonnull Long productId) {

        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return OperationResult.error("Not logged in");
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return OperationResult.error("You are not logged in as customer");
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
        productReview.setFromCustomer(customer);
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
