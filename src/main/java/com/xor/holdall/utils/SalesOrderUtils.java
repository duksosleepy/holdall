package com.xor.holdall.utils;

import com.xor.groundwork.springboot.ApplicationContextProvider;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderItem;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteCreditApply;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPackagingStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderPaymentStatus;
import com.xor.holdall.data.model.salesorder.minimaldata.SalesOrderShippingStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageItem;
import com.xor.holdall.data.model.salespackage.SalesOrderPackageStatus;
import com.xor.holdall.data.repository.salesorder.creditnote.CreditNoteCreditApplyRepository;
import com.xor.holdall.data.repository.salesorder.creditnote.CreditNoteRefundRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentApplyRepository;
import com.xor.holdall.data.repository.salesorder.customerpayments.CustomerPaymentRefundRepository;
import com.xor.holdall.data.repository.salespackage.SalesOrderPackageItemRepository;
import com.xor.holdall.data.repository.salespackage.SalesOrderPackageRepository;
import com.xor.holdall.data.repository.salesrefund.SalesOrderRefundItemRepository;
import com.xor.holdall.data.repository.salesreturn.SalesReturnItemRepository;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Objects;

public abstract class SalesOrderUtils {
    public static double calculateQuantityRefunded(SalesOrderItem salesOrderItem) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderRefundItemRepository.class);
        return repo.getTotalRefundedQuantityBySoItemId(salesOrderItem.getId());
    }

    public static double calculateQuantityReturned(SalesOrderItem salesOrderItem) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesReturnItemRepository.class);
        return repo.getTotalReturnedQuantityBySoItemId(salesOrderItem.getId());
    }

    public static double calculateQuantityPackaged(SalesOrderItem salesOrderItem) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderPackageItemRepository.class);
        return repo.getTotalPackagedQuantityBySoItemId(salesOrderItem.getId(),
                List.of(SalesOrderPackageStatus.PACKAGED));
    }

    public static double calculateQuantityShipped(SalesOrderItem salesOrderItem) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderPackageItemRepository.class);
        return repo.getTotalPackagedQuantityBySoItemId(salesOrderItem.getId(),
                List.of(SalesOrderPackageStatus.SHIPPED, SalesOrderPackageStatus.DELIVERED));
    }

    public static void setAllQuantitiesToItem(SalesOrderItem item) {
        item.setQuantityRefunded(SalesOrderUtils.calculateQuantityRefunded(item));
        item.setQuantityReturned(SalesOrderUtils.calculateQuantityReturned(item));
        item.setQuantityPackaged(SalesOrderUtils.calculateQuantityPackaged(item));
        item.setQuantityShipped(SalesOrderUtils.calculateQuantityShipped(item));
    }

    public static List<CustomerPaymentRefund> getAllRefundsForOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(CustomerPaymentRefundRepository.class);
        return repo.findAllByOnOrderId(order.getId());
    }

    public static double calculateSalesOrderPaymentTotalRefundedAmount(SalesOrder order) {
        double totalRefundAmount = 0d;
        var refunds = SalesOrderUtils.getAllRefundsForOrder(order);
        for (CustomerPaymentRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static List<CreditNoteRefund> getAllCreditNoteRefundsForOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(CreditNoteRefundRepository.class);
        return repo.findAllByOnOrderId(order.getId());
    }

    public static double calculateSalesOrderCreditTotalRefundedAmount(SalesOrder order) {
        var refunds = SalesOrderUtils.getAllCreditNoteRefundsForOrder(order);
        double totalRefundAmount = 0d;
        for (CreditNoteRefund refund : refunds) {
            totalRefundAmount += refund.getRefundAmount();
        }

        return totalRefundAmount;
    }

    public static double calculateTotalRefundAmount(SalesOrder order) {
        return SalesOrderUtils.calculateSalesOrderPaymentTotalRefundedAmount(order) + SalesOrderUtils.calculateSalesOrderCreditTotalRefundedAmount(order);
    }

    public static List<SalesOrderPackage> getPackagesForOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderPackageRepository.class);
        return repo.findAllByForOrderId(order.getId());
    }

    public static SalesOrderPackagingStatus getPackagingStatusFromOrder(SalesOrder order) {
        var packages = SalesOrderUtils.getPackagesForOrder(order);
        boolean allItemsPackaged = true;

        if (CollectionUtils.isEmpty(packages)) {
            return SalesOrderPackagingStatus.NOT_PACKAGED;
        }

        for (SalesOrderItem salesOrderItem : order.getItems()) {
            double quantityPackaged = 0d;
            for (SalesOrderPackage salesOrderPackage : packages) {
                for (SalesOrderPackageItem salesOrderPackageItem : salesOrderPackage.getItems()) {
                    if (Objects.equals(salesOrderPackageItem.getSoItem().getId(), salesOrderItem.getId())) {
                        quantityPackaged += salesOrderPackageItem.getQuantity();
                    }
                }
            }

            var quantityRefunded = SalesOrderUtils.calculateQuantityRefunded(salesOrderItem);
            if (quantityPackaged < (salesOrderItem.getQuantity() - quantityRefunded)) {
                allItemsPackaged = false;
                break;
            }
        }

        return allItemsPackaged ? SalesOrderPackagingStatus.PACKAGED : SalesOrderPackagingStatus.PARTIALLY_PACKAGED;
    }

    public static SalesOrderShippingStatus getShippingStatusFromOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderPackageRepository.class);
        var packages = repo.findAllByForOrderId(order.getId());
        boolean allPackagesShipped = true;
        boolean partiallyShipped = false;

        if (CollectionUtils.isEmpty(packages)) {
            return SalesOrderShippingStatus.NOT_SHIPPED;
        }

        for (SalesOrderPackage salesOrderPackage : packages) {
            if (Objects.equals(salesOrderPackage.getStatus(), SalesOrderPackageStatus.PACKAGED)) {
                allPackagesShipped = false;
            } else {
                partiallyShipped = true;
            }
        }

        if (allPackagesShipped) {
            var packagingStatus = SalesOrderUtils.getPackagingStatusFromOrder(order);
            if (!Objects.equals(packagingStatus, SalesOrderPackagingStatus.PACKAGED)) {
                allPackagesShipped = false;
            }
        }

        return allPackagesShipped ? SalesOrderShippingStatus.SHIPPED : partiallyShipped ? SalesOrderShippingStatus.PARTIALLY_SHIPPED : SalesOrderShippingStatus.NOT_SHIPPED;
    }

    public static SalesOrderShippingStatus getDeliveredStatusFromOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(SalesOrderPackageRepository.class);
        var packages = repo.findAllByForOrderId(order.getId());
        boolean allPackagesDelivered = true;

        if (CollectionUtils.isEmpty(packages)) {
            return SalesOrderShippingStatus.NOT_SHIPPED;
        }

        for (SalesOrderPackage salesOrderPackage : packages) {
            if (!Objects.equals(salesOrderPackage.getStatus(), SalesOrderPackageStatus.DELIVERED)) {
                allPackagesDelivered = false;
            }
        }

        return allPackagesDelivered ? SalesOrderShippingStatus.DELIVERED : SalesOrderShippingStatus.SHIPPED;
    }

    public static SalesOrderPaymentStatus getPaymentStatusForOrder(SalesOrder order) {
        SalesOrderPaymentStatus paymentStatus = SalesOrderPaymentStatus.UNPAID;
        var paymentsApplied = SalesOrderUtils.getPaymentsForOrder(order);

        Double totalPaid = 0D;
        if (CollectionUtils.isNotEmpty(paymentsApplied)) {
            for (CustomerPaymentApply orderPayment : paymentsApplied) {
                totalPaid += orderPayment.getAmountApplied();
            }
        }

        if (totalPaid <= 0) {
            return SalesOrderPaymentStatus.UNPAID;
        }

        if (totalPaid < order.getTotalAmount()) {
            paymentStatus = SalesOrderPaymentStatus.PARTIALLY_PAID;
        } else {
            paymentStatus = SalesOrderPaymentStatus.PAID;
        }
        return paymentStatus;
    }

    public static List<CustomerPaymentApply> getPaymentsForOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(CustomerPaymentApplyRepository.class);
        return repo.findByOnOrderId(order.getId());
    }

    public static List<CreditNoteCreditApply> getCreditsAppliedForOrder(SalesOrder order) {
        var repo = ApplicationContextProvider.getApplicationContext().getBean(CreditNoteCreditApplyRepository.class);
        return repo.findAllByAppliedOnOrderId(order.getId());
    }

    public static double calculateSalesOrderPaymentTotalAmount(SalesOrder order) {
        var payments = SalesOrderUtils.getPaymentsForOrder(order);
        double totalPaymentsAmount = 0d;
        for (CustomerPaymentApply paymentApply : payments) {
            totalPaymentsAmount += paymentApply.getAmountApplied();
        }

        return totalPaymentsAmount;
    }

    public static double calculateSalesOrderCreditAppliedAmount(SalesOrder order) {
        var creditsApplied = SalesOrderUtils.getCreditsAppliedForOrder(order);
        double totalCreditAppliedAmount = 0d;
        for (CreditNoteCreditApply creditApply : creditsApplied) {
            totalCreditAppliedAmount += creditApply.getAmountApplied();
        }

        return totalCreditAppliedAmount;
    }

    public static double calculateTotalPaidAmount(SalesOrder order) {
        return SalesOrderUtils.calculateSalesOrderPaymentTotalAmount(order) + SalesOrderUtils.calculateSalesOrderCreditAppliedAmount(order);
    }


}
