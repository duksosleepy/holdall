package com.xor.holdall.data.repository.dashboard;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.dashboard.LedgerEntry;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface LedgerEntryRepository extends GWPagingSortingAndSearchRepo<LedgerEntry, Long> {
    @Query(value = "SELECT sum(lg.amount) FROM LedgerEntry lg")
    public Double getTotalAmountTillDate();
}
