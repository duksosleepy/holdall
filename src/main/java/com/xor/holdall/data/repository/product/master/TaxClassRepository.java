package com.xor.holdall.data.repository.product.master;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.product.masters.TaxClass;
import org.springframework.stereotype.Repository;

@Repository
public interface TaxClassRepository extends GWPagingSortingAndSearchRepo<TaxClass, Long> {

    public TaxClass findByTax(Double tax);

}
