package com.xor.holdall.data.service.salespackage;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.CurrentFinancialYearData;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salespackage.SalesOrderPackageRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesOrderPackageService extends AbstractEntityFilterableCrudService<SalesOrderPackage, String> {
    private final AppMailSenderHelper mailSenderHelper;
    private final SalesOrderPackageRepository _repo;
    private final SalesOrderItemRepository itemRepository;

    protected SalesOrderPackageService(SalesOrderPackageRepository repo,
                                       AppMailSenderHelper mailSenderHelper,
                                       SalesOrderItemRepository itemRepository) {
        super(repo);
        this._repo = repo;
        this.mailSenderHelper = mailSenderHelper;
        this.itemRepository = itemRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(SalesOrderPackage salesOrderPackage) {
        if (StringUtils.isBlank(salesOrderPackage.getPackageNo())) {
            CurrentFinancialYearData currentFinancialYearData = CommonUtils.getCurrentFinancialYearData();
            String packageNo = currentFinancialYearData.getYearInStringFormat() + "-" + (getRepository().count() + 1);
            salesOrderPackage.setPackageNo(packageNo);
        }
    }

    private void afterSaveNew(SalesOrderPackage salesOrderPackage) {
        if (CollectionUtils.isNotEmpty(salesOrderPackage.getItems())) {
            for (SalesOrderPackageItem item : salesOrderPackage.getItems()) {
                var soItem = item.getSoItem();
                double quantityPackaged = soItem.getQuantityPackaged();
                soItem.setQuantityPackaged(quantityPackaged + item.getQuantity());
                itemRepository.save(soItem);
            }
        }
    }

    public void sendOrderDispatchMail(SalesOrderPackage orderPackage) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    mailSenderHelper.sendShipmentConfirmationEmail(orderPackage);
                    // smsSender.sendShipmentConfirmationSMS(order);
                }
            }).start();
        } catch (Exception e) {
        }
    }

    public List<SalesOrderPackage> findAllShipped() {
        return _repo.findAllByStatusIn(List.of(SalesOrderPackageStatus.SHIPPED));
    }

    public List<SalesOrderPackage> findAllByStatus(SalesOrderPackageStatus... status) {
        return _repo.findAllByStatusIn(List.of(status));
    }


}