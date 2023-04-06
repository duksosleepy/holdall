package com.xor.holdall.data.model.salesorder.trackingdetails;

import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Embeddable
public class SalesOrderTrackingDetails implements Serializable {

    @Enumerated(EnumType.STRING)
    private ShipmentStatus shipmentStatus;

    private LocalDateTime shipmentBookingDate;

    private LocalDateTime shipmentLastUpdatedDate;

    private LocalDate shipmentExpectedDate;

    private String shipmentExtraInfo;

    private String shipmentOrigin;

    private String shipmentDesination;

    private String manifestNo;

    public ShipmentStatus getShipmentStatus() {
        return this.shipmentStatus;
    }

    public void setShipmentStatus(ShipmentStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public LocalDateTime getShipmentBookingDate() {
        return this.shipmentBookingDate;
    }

    public void setShipmentBookingDate(LocalDateTime shipmentBookingDate) {
        this.shipmentBookingDate = shipmentBookingDate;
    }

    public LocalDateTime getShipmentLastUpdatedDate() {
        return this.shipmentLastUpdatedDate;
    }

    public void setShipmentLastUpdatedDate(LocalDateTime shipmentLastUpdatedDate) {
        this.shipmentLastUpdatedDate = shipmentLastUpdatedDate;
    }

    public LocalDate getShipmentExpectedDate() {
        return this.shipmentExpectedDate;
    }

    public void setShipmentExpectedDate(LocalDate shipmentExpectedDate) {
        this.shipmentExpectedDate = shipmentExpectedDate;
    }

    public String getShipmentExtraInfo() {
        return this.shipmentExtraInfo;
    }

    public void setShipmentExtraInfo(String shipmentExtraInfo) {
        this.shipmentExtraInfo = shipmentExtraInfo;
    }

    public String getShipmentOrigin() {
        return this.shipmentOrigin;
    }

    public void setShipmentOrigin(String shipmentOrigin) {
        this.shipmentOrigin = shipmentOrigin;
    }

    public String getShipmentDesination() {
        return this.shipmentDesination;
    }

    public void setShipmentDesination(String shipmentDesination) {
        this.shipmentDesination = shipmentDesination;
    }

    public String getManifestNo() {
        return this.manifestNo;
    }

    public void setManifestNo(String manifestNo) {
        this.manifestNo = manifestNo;
    }
}
