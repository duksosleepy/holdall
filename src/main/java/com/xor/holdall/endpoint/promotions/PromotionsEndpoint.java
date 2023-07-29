package com.xor.holdall.endpoint.promotions;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.blog.BlogData;
import com.xor.holdall.data.model.promotions.PromotionalCoupon;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.promotions.PromotionalCouponRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
import com.xor.holdall.utils.EComAppUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Endpoint
@AnonymousAllowed
public class PromotionsEndpoint {
    private final PromotionalCouponRepository promotionalCouponRepository;

    private final CustomerRepository customerRepository;

    private final SalesOrderRepository salesOrderRepository;

    public PromotionsEndpoint(PromotionalCouponRepository promotionalCouponRepository,
                              CustomerRepository customerRepository, SalesOrderRepository salesOrderRepository) {
        this.promotionalCouponRepository = promotionalCouponRepository;
        this.customerRepository = customerRepository;
        this.salesOrderRepository = salesOrderRepository;
    }

    @Nullable
    public PromotionalCoupon getById(long id) {
        return promotionalCouponRepository.findById(id).orElse(null);
    }

    @Nonnull
    public List<@Nonnull PromotionalCoupon> getAllPromotionsDataBut(@Nonnull List<@Nonnull Long> ids) {
        return promotionalCouponRepository.findAllByIdNotInOrderByCreationDateDesc(ids);
    }


    @Nonnull
    public List<@Nonnull PromotionalCoupon> getAllCoupons() {
        return CommonUtils.iterableToList(promotionalCouponRepository.findAll());
    }

    @Nonnull
    public List<PromotionalCoupon> getAllCouponsForProduct(long productId) {
        var coupons = promotionalCouponRepository.findAllByProducts_idAndApprovalStatusIn(productId, ApprovalStatus.getActiveCompatibleStatus());
        List<PromotionalCoupon> result = new ArrayList<>();
        for (PromotionalCoupon coupon : coupons) {
            var valid = EComAppUtils.isCouponValidForCurrentUser(coupon, salesOrderRepository, customerRepository);
            if (valid.isOk()) {
                result.add(coupon);
            }
        }

        return result;
    }

    @Nullable
    public OperationResult<PromotionalCoupon> getIdValidForCurrentCustomer(String couponCode) {
        var coupon = promotionalCouponRepository.findByCouponCodeIgnoreCaseAndApprovalStatusIn(couponCode, ApprovalStatus.getActiveCompatibleStatus());

        if (Objects.isNull(coupon)) {
            return OperationResult.error("Sorry coupon code is not valid!");
        }

        return EComAppUtils.isCouponValidForCurrentUser(coupon, salesOrderRepository, customerRepository);
    }
}
