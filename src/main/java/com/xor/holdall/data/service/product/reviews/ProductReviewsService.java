package com.xor.holdall.data.service.product.reviews;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.reviews.ProductReview;
import com.xor.holdall.data.repository.product.reviews.ProductReviewsRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ProductReviewsService extends AbstractEntityFilterableCrudService<ProductReview, ProductReviewsFilter> {

    private ProductReviewsRepository _reviewsRepository;

    protected ProductReviewsService(ProductReviewsRepository reviewsRepository) {
        super(reviewsRepository);
        _reviewsRepository = reviewsRepository;
    }

    @Override
    public Page<ProductReview> findAnyMatchingByFilter(Optional<ProductReviewsFilter> filter, Pageable pageable) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().findAll(pageable);
        }

        ProductReviewsFilter reviewsFilters = filter.get();
        if (CollectionUtils.isEmpty(reviewsFilters.getApprovalStatus())) {
            reviewsFilters.setApprovalStatus(ApprovalStatus.asList());
        }

        return _reviewsRepository.findAllByApprovalStatusInOrderByCreationDateDesc(reviewsFilters.getApprovalStatus(),
                pageable);
    }

    @Override
    public long countAnyMatchingByFilter(Optional<ProductReviewsFilter> filter) {
        if (filter == null || !filter.isPresent()) {
            return getRepository().count();
        }

        ProductReviewsFilter reviewsFilters = filter.get();
        if (CollectionUtils.isEmpty(reviewsFilters.getApprovalStatus())) {
            reviewsFilters.setApprovalStatus(ApprovalStatus.asList());
        }

        return _reviewsRepository.countByApprovalStatusIn(reviewsFilters.getApprovalStatus());
    }

}
