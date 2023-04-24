package com.xor.holdall.data.repository.salesexchange;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesExchangeReturnRepository extends GWPagingSortingAndSearchRepo<SalesExchangeReturn, Long> {
    public List<SalesExchangeReturn> findByForOrderIdAndApprovalStatusIn(Long orignalOrderId, List<ApprovalStatus> status);

    public List<SalesExchangeReturn> findByPlacedOrderIdAndApprovalStatusIn(Long orignalOrderId, List<ApprovalStatus> status);
}
