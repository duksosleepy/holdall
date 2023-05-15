package com.xor.holdall.config;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.utils.GWConstants;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.trackingdetails.SalesOrderTrackingDetails;
import com.xor.holdall.data.model.salesorder.trackingdetails.ShipmentStatus;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderOperations;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salespackage.SalesOrderPackageService;
import com.xor.holdall.restdataoperations.DTDC.DTDCRestDataOperations;
import com.xor.holdall.restdataoperations.DTDC.model.DTDCTrackingRequest;
import com.xor.holdall.restdataoperations.DTDC.model.DTDCTrackingResponse;
import com.xor.holdall.restdataoperations.DTDC.model.TrackDetail;
import com.xor.holdall.utils.EComAppUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableScheduling
public class OperationsScheduler implements HasLogger {
    private final SalesOrderService soService;
    private final SalesOrderPackageService packageService;
    private final SalesOrderOperations soOperations;
    private final DTDCRestDataOperations dtdcOperations;

    private final WarehouseRepository warehouseRepository;

    public OperationsScheduler(SalesOrderService soService, SalesOrderPackageService packageService,
                               SalesOrderOperations soOperations, DTDCRestDataOperations dtdcOperations,
                               WarehouseRepository warehouseRepository) {
        this.soService = soService;
        this.packageService = packageService;
        this.soOperations = soOperations;
        this.dtdcOperations = dtdcOperations;
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional
    @Scheduled(fixedDelay = 2, timeUnit = TimeUnit.HOURS)
    public void salesOrderCancelScheduler() {
        if (GWConstants.DEV_MODE_ENABLED) {
            return;
        }

        List<SalesOrder> pendingPaymentOrders = soService.findByOrderStatus(SalesOrderStatus.PENDING_PAYMENT, CommonUtils.iterableToList(warehouseRepository.findAll()));
        for (SalesOrder salesOrder : pendingPaymentOrders) {
            long differenceMin = ChronoUnit.MINUTES.between(salesOrder.getCreationDate(),
                    LocalDateTime.now());
            long differenceHours = ChronoUnit.HOURS.between(salesOrder.getCreationDate(),
                    LocalDateTime.now());
            if (salesOrder.isExchangeOrder() ? differenceHours > 24 : differenceMin > 120) {
                try {
                    logInfo("Cancelling Order   >> " + salesOrder.getOrderNo());
                    salesOrder.setFailMarkBySystem(true);
                    soOperations.revertOrder(salesOrder.getId(), "Cancelled by system scheduler");
                } catch (Exception e) {
                    e.printStackTrace();
                    logInfo("Cancelling Failed >> " + salesOrder.getOrderNo() + " due to " + e.getMessage());
                }
            }
        }
    }

    //    @Transactional
//    @Scheduled(fixedDelay = 2, timeUnit = TimeUnit.HOURS)
    public void salesOrderTrackingInfoUpdater() {
        if (GWConstants.DEV_MODE_ENABLED) {
            return;
        }

        List<SalesOrderPackage> allByShippingDetailsIsNull = packageService.findAllShipped();
        int totalProcessed = 0;
        for (SalesOrderPackage salesOrderPackage : allByShippingDetailsIsNull) {
            if (StringUtils.equals(salesOrderPackage.getShippingDetails().getCarrier().getName(), "DTDC")) {
                if (CollectionUtils.isEmpty(salesOrderPackage.getTrackingDetails())
                        || !Objects.equals(ShipmentStatus.DELIVERED,
                        salesOrderPackage.getTrackingDetails().get(salesOrderPackage.getTrackingDetails().size() - 1)
                                .getShipmentStatus())) {

                    if (CollectionUtils.isNotEmpty(salesOrderPackage.getTrackingDetails())
                            && Objects.equals(ShipmentStatus.DELIVERED,
                            salesOrderPackage.getTrackingDetails().get(salesOrderPackage.getTrackingDetails().size() - 1)
                                    .getShipmentStatus())) {
                        continue;
                    }

                    totalProcessed++;
                    logInfo("Fetching tracking details for " + salesOrderPackage.getShippingDetails().getTrackingNo());

                    DTDCTrackingResponse trackingDetails = dtdcOperations
                            .getTrackingDetails(
                                    new DTDCTrackingRequest(salesOrderPackage.getShippingDetails().getTrackingNo()));

                    if (Objects.isNull(trackingDetails)) {
                        logError("Fetching failed for " + salesOrderPackage.getShippingDetails().getTrackingNo());
                        continue;
                    }

                    if (trackingDetails.getStatusCode() == 200) {
                        LocalDateTime bookingDate = EComAppUtils.parseDTDCDatetoLocalDateTime(
                                trackingDetails.getTrackHeader().getStrBookedDate(),
                                trackingDetails.getTrackHeader().getStrBookedTime());

                        LocalDate expectedDate = EComAppUtils.parseDTDCDatetoLocalDate(
                                trackingDetails.getTrackHeader().getStrExpectedDeliveryDate());

                        for (TrackDetail trackDetail : trackingDetails
                                .getTrackDetails()) {
                            ShipmentStatus shipmentStatus = parseShipmentStatus(trackDetail);
                            LocalDateTime lastUpdatedDate = EComAppUtils.parseDTDCDatetoLocalDateTime(
                                    trackDetail.getStrActionDate(),
                                    trackDetail.getStrActionTime());

                            boolean update = false;
                            List<SalesOrderTrackingDetails> savedDetails = salesOrderPackage.getTrackingDetails();
                            for (SalesOrderTrackingDetails details : savedDetails) {
                                if (Objects.equals(details.getShipmentStatus(), shipmentStatus)) {
                                    update = true;
                                    details.setShipmentStatus(shipmentStatus);
                                    details.setShipmentBookingDate(bookingDate);
                                    details.setShipmentExpectedDate(expectedDate);
                                    details.setShipmentLastUpdatedDate(lastUpdatedDate);
                                    details.setManifestNo(trackDetail.getStrManifestNo());
                                    details.setShipmentDesination(trackDetail.getStrDestination());
                                    details.setShipmentOrigin(trackDetail.getStrOrigin());
                                    details.setShipmentExtraInfo(trackDetail.getSTrRemarks());
                                }
                            }

                            if (!update) {
                                SalesOrderTrackingDetails tracking = new SalesOrderTrackingDetails();
                                tracking.setShipmentStatus(shipmentStatus);
                                tracking.setShipmentBookingDate(bookingDate);
                                tracking.setShipmentExpectedDate(expectedDate);
                                tracking.setShipmentLastUpdatedDate(lastUpdatedDate);
                                tracking.setManifestNo(trackDetail.getStrManifestNo());
                                tracking.setShipmentDesination(trackDetail.getStrDestination());
                                tracking.setShipmentOrigin(trackDetail.getStrOrigin());
                                tracking.setShipmentExtraInfo(trackDetail.getSTrRemarks());

                                if (shipmentStatus == ShipmentStatus.DELIVERED) {
                                    salesOrderPackage.setStatus(SalesOrderPackageStatus.DELIVERED);
                                }

                                salesOrderPackage.getTrackingDetails().add(tracking);
                            }

                        }

                        packageService.save(salesOrderPackage);
                    } else {
                        logError("Fetching failed for " + salesOrderPackage.getShippingDetails().getTrackingNo());
                    }
                }
            }
        }

        logInfo("Done updating tracking details, Total processed: " + totalProcessed);
    }

    public ShipmentStatus parseShipmentStatus(TrackDetail trackDetail) {
        ShipmentStatus status = ShipmentStatus.IN_TRANSIT;
        switch (trackDetail.getStrCode()) {
            case "BKD":
                status = ShipmentStatus.BOOKED;
                break;

            case "OUTDLV":
                status = ShipmentStatus.OUT_FOR_DELIVERY;
                break;

            case "DLV":
                status = ShipmentStatus.DELIVERED;
                break;

            default:
                status = ShipmentStatus.IN_TRANSIT;
        }

        return status;
    }
}