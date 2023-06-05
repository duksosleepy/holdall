package com.xor.holdall.data.service.daybook;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.daybook.DaybookOpeningData;
import com.xor.holdall.data.repository.daybook.DaybookOpeningDataRepository;
import com.xor.holdall.data.service.warehouse.WarehouseTransactionService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class DaybookOpeningDataService extends AbstractEntityFilterableCrudService<DaybookOpeningData, String> {

    private final DaybookOpeningDataRepository _repo;
    private final WarehouseTransactionService warehouseTransactionService;


    protected DaybookOpeningDataService(DaybookOpeningDataRepository repo, WarehouseTransactionService warehouseTransactionService) {
        super(repo);
        this._repo = repo;
        this.warehouseTransactionService = warehouseTransactionService;
        addAfterSaveNewCallback(this::afterSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void afterSaveNew(DaybookOpeningData daybookOpeningData) {
        warehouseTransactionService.saveTransactionFor(daybookOpeningData);
    }

    private void afterSave(DaybookOpeningData daybookOpeningData) {
        warehouseTransactionService.updateTransactionFor(daybookOpeningData);
    }

    @Override
    public void delete(DaybookOpeningData entity) {
        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
        super.delete(entity);
        getRepository().setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
    }

    public DaybookOpeningData findDaybookOpeningDataForToday(long warehouseId) {
        return _repo.findByCreationDateBetweenAndWarehouseId(CommonUtils.getStartOfTheDay(), CommonUtils.getEndOfTheDay(), warehouseId);
    }

}
