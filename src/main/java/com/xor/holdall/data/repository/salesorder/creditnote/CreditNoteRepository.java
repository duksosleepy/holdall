package com.xor.holdall.data.repository.salesorder.creditnote;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditNoteRepository extends GWPagingSortingAndSearchRepo<CreditNote, Long> {
    public List<CreditNote> findByForReturnForOrderId(Long orderId);
}
