package com.xor.holdall.data.repository.salesorder;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalesReturnRepository extends GWPagingSortingAndSearchRepo<SalesReturn, Long> {
    public List<SalesReturn> findByForOrderIdAndApprovalStatusIn(Long orignalOrderId, List<ApprovalStatus> status);

    public List<SalesReturn> findByPlacedOrderIdAndApprovalStatusIn(Long orignalOrderId, List<ApprovalStatus> status);
}
