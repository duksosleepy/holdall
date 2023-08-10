package com.xor.holdall.data.repository.product.reviews;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.reviews.ProductReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductReviewsRepository extends GWPagingSortingAndSearchRepo<ProductReview, Long> {
    public int countAllByForProductAndApprovalStatusIn(Product product,
            List<ApprovalStatus> approvalStatus);

    public List<ProductReview> findAllByForProductAndApprovalStatusIn(Product product,
            List<ApprovalStatus> approvalStatus);

    public Page<ProductReview> findAllByForProductAndApprovalStatusIn(Product product,
            List<ApprovalStatus> approvalStatus, Pageable pageable);

    public List<ProductReview> findAllByForProductAndRatingEqualsAndApprovalStatusIn(Product product, double rating,
                                                                      List<ApprovalStatus> approvalStatus);

    public Page<ProductReview> findAllByForProductAndRatingEqualsAndApprovalStatusIn(Product product, double rating,
                                                                                     List<ApprovalStatus> approvalStatus, Pageable pageable);

    public List<ProductReview> findAllByForProductIdAndApprovalStatusIn(long productId,
            List<ApprovalStatus> approvalStatus);

    public Page<ProductReview> findAllByApprovalStatusInOrderByCreationDateDesc(List<ApprovalStatus> approvalStatus,
            Pageable page);

    public long countByApprovalStatusIn(List<ApprovalStatus> approvalStatus);
}
