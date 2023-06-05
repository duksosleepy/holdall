package com.xor.holdall.data.repository.daybook;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.daybook.DaybookOpeningData;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface DaybookOpeningDataRepository extends GWPagingSortingAndSearchRepo<DaybookOpeningData, Long> {
    public DaybookOpeningData findByCreationDateBetweenAndWarehouseId(LocalDateTime startDate, LocalDateTime endDate, long warehouseId);
}
