package com.xor.holdall.data.repository.salesorder.creditnote;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditNoteRefundRepository extends GWPagingSortingAndSearchRepo<CreditNoteRefund, Long> {
    public List<CreditNoteRefund> findAllByCreditNoteId(Long id);

    public List<CreditNoteRefund> findAllByOnOrderId(Long id);
}
