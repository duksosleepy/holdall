package com.xor.holdall.data.model.salesorder;

import com.xor.holdall.data.model.carrier.DispatchCarrier;

import javax.annotation.Nonnull;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

@Embeddable
public class SOShippingDetails {

    @Nonnull
    @NotNull
    @ManyToOne
    @JoinColumn(name = "carrier_id", nullable = true)
    private DispatchCarrier carrier;

    @Size(min = 0, max = 50)
    private String trackingNo;

    // @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime shipmentDate = LocalDateTime.now();

    private String notes = "";

    public DispatchCarrier getCarrier() {
        return this.carrier;
    }

    public void setCarrier(DispatchCarrier carrierName) {
        this.carrier = carrierName;
    }

    public String getTrackingNo() {
        return this.trackingNo;
    }

    public void setTrackingNo(String trackingNo) {
        this.trackingNo = trackingNo;
    }

    public LocalDateTime getShipmentDate() {
        return this.shipmentDate;
    }

    public void setShipmentDate(LocalDateTime shipmentDate) {
        this.shipmentDate = shipmentDate;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
