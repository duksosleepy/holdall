package com.xor.holdall.config;

import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.restapiconnection.RestConnection;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.repository.restapiconnection.RestConnectionRepository;
import com.xor.holdall.data.restendpoint.RestEndpointConstants;
import com.xor.holdall.data.service.salesorder.SalesOrderFilters;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.restdataoperations.instamojo.InstamojoRestDataOperations;
import com.xor.holdall.restdataoperations.instamojo.model.InstamojoPaymentResponse;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Configuration
public class OldSalesOrderPaymentDetailsMigration implements HasLogger {
    @Autowired
    private SalesOrderService soServive;

    @Autowired
    private CustomerPaymentService paymentService;

    @Autowired
    private InstamojoRestDataOperations instamojoOperations;

    @Autowired
    private RestConnectionRepository restConnectionRepository;

    boolean updatePaymentReceivedAtDate = false;

    @PostConstruct
    public void postConstruct() {
//         migrateOldOrderPaymentData();
    }

    public void migrateOldOrderPaymentData() {
        logInfo("Updating payments");
        if (updatePaymentReceivedAtDate) {
            List<CustomerPayment> payments = CommonUtils.iterableToList(paymentService.findAll());
            for (CustomerPayment payment : payments) {
                payment.setPaymentReceviedAt(payment.getCreationDate());
                paymentService.save(payment);
                logInfo("Updated " + payment.getId());
            }
        }

        int totalUpdated = 0;
        var connections = CommonUtils.iterableToCollection(restConnectionRepository.findAll());
        SalesOrderFilters filter = new SalesOrderFilters();
        filter.setOrderStatus(Arrays.asList(SalesOrderStatus.DELIVERED, SalesOrderStatus.SHIPPED));
        var orders = soServive.findAnyMatching(Optional.of(filter));
        for (SalesOrder order : orders) {
            if (CollectionUtils.isNotEmpty(order.getOrderPayments())) {
                continue;
            }

            String paymentId = order.getPaymentInfo().getRazorPayPaymentId();
            InstamojoPaymentResponse paymentDetails = instamojoOperations.getPaymentDetails(paymentId);

            Double amount = CommonUtils.mathRound(paymentDetails.getAmount());
            Double fees = CommonUtils.mathRound(paymentDetails.getFees());
            Double totalTax = CommonUtils.mathRound(paymentDetails.getTotalTaxes());

            Double finalAmount = amount - fees - totalTax;
            finalAmount = CommonUtils.mathRound(finalAmount);
            // if (!order.isExchangeOrder()) {
            // finalAmount = (order.getTotalAmount() > finalAmount) ? order.getTotalAmount()
            // : finalAmount;
            // }

            if (Objects.equals(Boolean.TRUE, paymentDetails.getStatus())) {
                logInfo("Updating order: " + order.getOrderNo());
                CustomerPayment customerPayment = new CustomerPayment();
                customerPayment.setCustomer(order.getCustomer());
                customerPayment.setPaymentId(paymentDetails.getID());
                customerPayment.setAmount(finalAmount);
                customerPayment.setFees(fees);
                customerPayment.setTotalTaxes(totalTax);
                customerPayment.setInstrumentType(paymentDetails.getInstrumentType());
                customerPayment.setBillingInstrument(paymentDetails.getBillingInstrument());
                customerPayment.setPayoutURL(paymentDetails.getPayout());
                customerPayment.setPaymentMethod(AppConstants.PAYMENT_METHOD_INSTAMOJO);
                customerPayment.setPaymentURL(order.getPaymentInfo().getPaymentURL());
                customerPayment.setPaymentReceviedAt(order.getCreationDate());

                for (RestConnection connection : connections) {
                    String foundPaymentId = order.getExternalData(connection,
                            RestEndpointConstants.ZOHO.getCustomerPaymentIdColName());
                    if (StringUtils.isNotBlank(foundPaymentId)) {
                        logInfo("Found payment Id at ZOHO: " + foundPaymentId);
                        customerPayment.setExternalData(connection,
                                RestEndpointConstants.ZOHO.getCustomerPaymentIdColName(), foundPaymentId);
                    }

                }

                customerPayment = paymentService.save(customerPayment);

                CustomerPaymentApply applyPayment = new CustomerPaymentApply();
                applyPayment.setOnOrder(order);
                applyPayment.setOrderNo(order.getOrderNo());
                applyPayment.setPayment(customerPayment);
                applyPayment.setAmountApplied(customerPayment.getAmount());
                applyPayment.setCreationDate(order.getCreationDate());
                paymentService.getCustomerPaymentApplyRepository().save(applyPayment);

                totalUpdated++;
            }
        }

        logInfo("Total " + totalUpdated + " orders updated");
    }

}
