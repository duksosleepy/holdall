package com.xor.holdall.data.repository.salesreturn;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.salesreturn.SalesReturn;

import java.util.List;

public interface SalesReturnRepository extends GWPagingSortingAndSearchRepo<SalesReturn, Long> {
    public List<SalesReturn> findAllByForOrderId(long id);
}
