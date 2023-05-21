package com.xor.holdall.data.service.salespackage;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.CurrentFinancialYearData;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.repository.salesorder.SalesOrderItemRepository;
import com.xor.holdall.data.repository.salesorder.SalesOrderRepository;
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

    private final SalesOrderRepository orderRepository;

    protected SalesOrderPackageService(SalesOrderPackageRepository repo,
                                       AppMailSenderHelper mailSenderHelper,
                                       SalesOrderItemRepository itemRepository,
                                       SalesOrderRepository orderRepository) {
        super(repo);
        this._repo = repo;
        this.mailSenderHelper = mailSenderHelper;
        this.itemRepository = itemRepository;
        this.orderRepository = orderRepository;
        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveNewCallback(this::afterSaveNew);
    }

    private void beforeSaveNew(SalesOrderPackage salesOrderPackage) {
        if (StringUtils.isBlank(salesOrderPackage.getPackageNo())) {
            CurrentFinancialYearData currentFinancialYearData = CommonUtils.getCurrentFinancialYearData();
            String packageNo = "SOPKG-" + currentFinancialYearData.getYearInStringFormat() + "-" + (_repo.countAllByWarehouseId(salesOrderPackage.getWarehouse().getId()) + 1);
            salesOrderPackage.setPackageNo(packageNo);
        }
    }

    private void afterSaveNew(SalesOrderPackage salesOrderPackage) {
        salesOrderPackage.getForOrder().addLogEntry("Package " + salesOrderPackage.getPackageNo() + " created.");
        orderRepository.save(salesOrderPackage.getForOrder());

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

    public List<SalesOrderPackage> findAllByStatus(List<SalesOrderPackageStatus> status) {
        return _repo.findAllByStatusIn(status);
    }

    public List<SalesOrderPackage> findAllByForOrderId(long salesOrderId) {
        return _repo.findAllByForOrderId(salesOrderId);
    }
}