package com.xor.holdall.data.service.salesorder.exchange;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.salesorder.exchange.SalesReturn;
import com.xor.holdall.data.repository.salesorder.SalesReturnRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesReturnService extends AbstractEntityFilterableCrudService<SalesReturn, String> {

    private final SalesReturnRepository _repo;

    public SalesReturnService(SalesReturnRepository repo) {
        super(repo);
        this._repo = repo;

        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(SalesReturn salesReturn) {
        if (StringUtils.isEmpty(salesReturn.getSalesReturnNo())) {
            salesReturn.setSalesReturnNo("PTSR2223-" + (_repo.count() + 1));
        }
    }

    synchronized private void afterSaveNew(SalesReturn salesReturn) {
    }

    public SalesReturn findByForOrderId(Long orignalOrderId, List<ApprovalStatus> status) {
        var returns = _repo.findByForOrderIdAndApprovalStatusIn(orignalOrderId, status);
        if (CollectionUtils.isNotEmpty(returns)) {
            return returns.get(0);
        }

        return null;
    }

    public SalesReturn findByPlacedOrderId(Long orignalOrderId, List<ApprovalStatus> status) {
        var returns = _repo.findByPlacedOrderIdAndApprovalStatusIn(orignalOrderId, status);
        if (CollectionUtils.isNotEmpty(returns)) {
            return returns.get(0);
        }

        return null;
    }

}
