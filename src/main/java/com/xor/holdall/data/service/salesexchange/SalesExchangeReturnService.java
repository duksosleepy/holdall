package com.xor.holdall.data.service.salesexchange;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.saleexchange.SalesExchangeReturn;
import com.xor.holdall.data.repository.salesexchange.SalesExchangeReturnRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesExchangeReturnService extends AbstractEntityFilterableCrudService<SalesExchangeReturn, String> {

    private final SalesExchangeReturnRepository _repo;

    public SalesExchangeReturnService(SalesExchangeReturnRepository repo) {
        super(repo);
        this._repo = repo;

        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(SalesExchangeReturn salesReturn) {
        if (StringUtils.isEmpty(salesReturn.getSalesReturnNo())) {
            var finYearData = CommonUtils.getCurrentFinancialYearData();
            salesReturn.setSalesReturnNo("HASR-" + finYearData.getYearInStringFormat() + (getRepository().count() + 1));
        }
    }

    synchronized private void afterSaveNew(SalesExchangeReturn salesReturn) {
    }

    public SalesExchangeReturn findByForOrderId(Long orignalOrderId, List<ApprovalStatus> status) {
        var returns = _repo.findByForOrderIdAndApprovalStatusIn(orignalOrderId, status);
        if (CollectionUtils.isNotEmpty(returns)) {
            return returns.get(0);
        }

        return null;
    }

    public SalesExchangeReturn findByPlacedOrderId(Long orignalOrderId, List<ApprovalStatus> status) {
        var returns = _repo.findByPlacedOrderIdAndApprovalStatusIn(orignalOrderId, status);
        if (CollectionUtils.isNotEmpty(returns)) {
            return returns.get(0);
        }

        return null;
    }

}
