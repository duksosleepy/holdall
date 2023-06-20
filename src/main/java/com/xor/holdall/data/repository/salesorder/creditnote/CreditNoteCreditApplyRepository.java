package com.xor.holdall.data.repository.salesorder.creditnote;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditNoteCreditApplyRepository extends GWPagingSortingAndSearchRepo<CreditNoteCreditApply, Long> {
    public List<CreditNoteCreditApply> findAllByCreditNoteId(long id);

    public List<CreditNoteCreditApply> findAllByAppliedOnOrderId(long orderId);
}
