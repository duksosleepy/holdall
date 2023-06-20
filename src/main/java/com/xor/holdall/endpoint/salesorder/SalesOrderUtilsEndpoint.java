package com.xor.holdall.endpoint.salesorder;

import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.utils.SalesOrderUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.PermitAll;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Endpoint
@PermitAll
public class SalesOrderUtilsEndpoint {

    private final SalesOrderService service;

    public SalesOrderUtilsEndpoint(SalesOrderService service) {
        this.service = service;
    }

    @Nonnull
    public List<@Nonnull SalesOrderPackage> getOrderPackages(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return Collections.emptyList();
        }

        return SalesOrderUtils.getPackagesForOrder(salesOrder);
    }

    @Nonnull
    public List<@Nonnull CustomerPaymentApply> getOrderPayments(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return Collections.emptyList();
        }

        return SalesOrderUtils.getPaymentsForOrder(salesOrder);
    }

    @Nonnull
    public List<@Nonnull CreditNoteCreditApply> getOrderCreditsApplied(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return Collections.emptyList();
        }

        return SalesOrderUtils.getCreditsAppliedForOrder(salesOrder);
    }

    @Nonnull
    public List<@Nonnull CustomerPaymentRefund> getOrderPaymentRefunds(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return Collections.emptyList();
        }

        return SalesOrderUtils.getAllRefundsForOrder(salesOrder);
    }

    @Nonnull
    public List<@Nonnull CreditNoteRefund> getOrderCreditNoteRefunds(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return Collections.emptyList();
        }

        return SalesOrderUtils.getAllCreditNoteRefundsForOrder(salesOrder);
    }

    @Nonnull
    public double calculateTotalRefundAmount(long orderId) {
        SalesOrder salesOrder = this.service.findById(orderId).orElse(null);
        if (Objects.isNull(salesOrder)) {
            return 0;
        }

        return SalesOrderUtils.calculateTotalRefundAmount(salesOrder);
    }

}
