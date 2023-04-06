package com.xor.holdall.data.repository.restapiconnection;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.restapiconnection.TempRestConnectionDetails;
import org.springframework.stereotype.Repository;

@Repository
public interface TempRestConnectionDetailsAPIRepository extends GWPagingSortingAndSearchRepo<TempRestConnectionDetails, Long> {
}
