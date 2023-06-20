package com.xor.holdall.config;

import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salespackage.SalesOrderPackage;
import com.xor.holdall.data.model.salesrefund.SalesOrderRefund;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.holdall.utils.SalesOrderUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Objects;

@Service
public class AppSMSSenderHelper {
    private final String API_KEY = "E0367-6BC6B";
    private final String USERNAME = "vardi";
    private final String SENDER = "VMFNLX";
    private final String baseUrl = "http://sms.thetechhub.in/websms/api/http/index.php?";
    private final String ORDER_CONFIRMATION_TEMPLATE_ID = "1207165812874579474";
    private final String SHIPMENT_CONFIRMATION_TEMPLATE_ID = "1207165812884551165";
    private final String PARTIAL_REFUND_CONFIRMATION_TEMPLATE_ID = "1207166090833541219";
    private final String ORDER_CANCELLED_TEMPLATE_ID = "1207166089731115632";

    public void sendOrderConfirmationSMS(SalesOrder order) {
        if (Objects.isNull(order.getCustomer()) || StringUtils.isBlank(order.getCustomer().getMobileNo())) {
            return;
        }

        String mobileNo = order.getCustomer().getMobileNo();
        // String mobileNo = "7768005773";
        double totalAmount = order.getTotalAmount() - SalesOrderUtils.calculateTotalRefundAmount(order);
        String message = "Dear {val}, a refund of Rs. {val} has been initiated on your order {val}. For more information, click My Account on holdall.com";
        String commaSeperatedValue = order.getCustomer().getFirstName().trim() + "," + order.getOrderNo() + ","
                + totalAmount;
        sendSMS(mobileNo, message, commaSeperatedValue, ORDER_CONFIRMATION_TEMPLATE_ID);
    }

    public void sendShipmentConfirmationSMS(SalesOrderPackage orderPackage) {
        var order = orderPackage.getForOrder();
        if (Objects.isNull(order.getCustomer()) || StringUtils.isBlank(order.getCustomer().getMobileNo())) {
            return;
        }

        String mobileNo = order.getCustomer().getMobileNo();
        // String mobileNo = "7666717931";
        String commaSeperatedValue = order.getCustomer().getFirstName() + "," + order.getOrderNo() + ","
                + orderPackage.getShippingDetails().getCarrier().getName()
                + (StringUtils.equalsIgnoreCase("NA", orderPackage.getShippingDetails().getTrackingNo()) ? ""
                : ("-" + orderPackage.getShippingDetails().getTrackingNo()));

        String message = "Dear {val}, order ID {val} has been dispatched via {val}. Continue shopping at holdall.com";

        sendSMS(mobileNo, message, commaSeperatedValue, SHIPMENT_CONFIRMATION_TEMPLATE_ID);
    }

    public void sendPartialRefundSMS(SalesOrderRefund redundDetails) {
        var order = redundDetails.getForOrder();
        if (Objects.isNull(order.getCustomer()) || StringUtils.isBlank(order.getCustomer().getMobileNo())) {
            return;
        }

        String mobileNo = order.getCustomer().getMobileNo();
        // String mobileNo = "7666717931";

        String message = "Dear {val}, a refund of Rs. {val} has been initiated your order {val}. For more information, click My Account on holdall.com";
        String commaSeperatedValue = order.getCustomer().getFirstName() + "," + redundDetails.getTotalRefundAmount() + ","
                + order.getOrderNo();

        sendSMS(mobileNo, message, commaSeperatedValue, PARTIAL_REFUND_CONFIRMATION_TEMPLATE_ID);
    }

    public void sendOrderCancelledSMS(SalesOrder order) {
        if (Objects.isNull(order.getCustomer()) || StringUtils.isBlank(order.getCustomer().getMobileNo())) {
            return;
        }

        String mobileNo = order.getCustomer().getMobileNo();
        // String mobileNo = "7666717931";

        String message = "Dear {val}, we are sorry to inform that we will have to cancel order {val} due to stock unavailability. A full refund of Rs. {val} has been initiated on your order. Please be patient, as it may take up to 7 working days for the payment gateway to process the refund.";
        String commaSeperatedValue = order.getCustomer().getFirstName() + ","
                + order.getOrderNo() + "," + order.getTotalAmount();

        sendSMS(mobileNo, message, commaSeperatedValue, ORDER_CANCELLED_TEMPLATE_ID);
    }

    public void sendSMS(String mobileNo, String message, String commaSeperatedValue, String templateId) {
        try {
            String requestUrl = baseUrl + "username=" + URLEncoder.encode(USERNAME, "UTF-8") + "&apikey="
                    + URLEncoder.encode(API_KEY, "UTF-8") +
                    "&apirequest=" + URLEncoder.encode("Template", "UTF-8") +
                    "&route=" + URLEncoder.encode("ServiceImplicit", "UTF-8") +
                    "&sender=" + URLEncoder.encode(SENDER, "UTF-8") +
                    "&mobile=" + URLEncoder.encode(mobileNo, "UTF-8") +
                    "&TemplateID=" + URLEncoder.encode(templateId, "UTF-8") +
                    "&Values=" + URLEncoder.encode(commaSeperatedValue, "UTF-8").replaceAll("\\+", "%20") +
                    "&message=" + URLEncoder.encode(message, "UTF-8").replaceAll("\\+", "%20");
            URL url = new URL(requestUrl);
            HttpURLConnection uc = (HttpURLConnection) url.openConnection();
            System.out.println(uc.getResponseMessage());
            uc.disconnect();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}