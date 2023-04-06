package com.xor.holdall.data.repository.carrier;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.carrier.DispatchCarrier;
import org.springframework.stereotype.Repository;

@Repository
public interface DispatchCarrierRepository extends GWPagingSortingAndSearchRepo<DispatchCarrier, Long> {

}
