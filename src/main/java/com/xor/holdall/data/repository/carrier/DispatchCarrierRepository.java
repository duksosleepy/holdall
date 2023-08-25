package com.xor.holdall.data.repository.carrier;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DispatchCarrierRepository extends GWPagingSortingAndSearchRepo<DispatchCarrier, Long> {
    public List<DispatchCarrier> findAllByShowOnCheckout(boolean show);

    public List<DispatchCarrier> findAllByShowOnPOSInvoice(boolean show);
}
